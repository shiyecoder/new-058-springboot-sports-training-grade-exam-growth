package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.entity.SysMenu;
import com.yuntu.sport.entity.SysOperationLog;
import com.yuntu.sport.entity.SysRole;
import com.yuntu.sport.entity.SysRoleMenu;
import com.yuntu.sport.entity.SysUser;
import com.yuntu.sport.mapper.SysMenuMapper;
import com.yuntu.sport.mapper.SysOperationLogMapper;
import com.yuntu.sport.mapper.SysRoleMapper;
import com.yuntu.sport.mapper.SysRoleMenuMapper;
import com.yuntu.sport.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统设置：用户管理、角色权限（为角色分配菜单）、菜单管理、操作日志、数据字典。
 *
 * 模板要求 8「必须有菜单管理、角色管理、为角色分配菜单；菜单按角色权限动态获取」，
 * 要求 12「隐藏菜单管理和分配菜单里的菜单管理选项」——菜单树接口带 includeHidden 参数，
 * 分配菜单场景不返回「菜单管理」节点，菜单管理页面本身才返回。
 */
@Service
public class AdminService {

    private static final Map<String, String> ROLE_LABEL = Map.of(
            "ORG", "机构管理员", "COACH", "教练", "PARENT", "家长");

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysOperationLogMapper logMapper;

    /* ==================== 用户 ==================== */

    public PageResult<Map<String, Object>> userPage(Map<String, Object> q) {
        String role = Params.str(q.get("role"));
        String keyword = Params.str(q.get("keyword"));
        Integer status = Params.intVal(q.get("status"), null);
        Page<SysUser> page = userMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<SysUser>lambdaQuery()
                        .eq(role != null, SysUser::getRoleCode, role)
                        .eq(status != null, SysUser::getStatus, status)
                        .and(keyword != null, w -> w.like(SysUser::getUsername, keyword)
                                .or().like(SysUser::getRealName, keyword))
                        .orderByAsc(SysUser::getRoleCode).orderByAsc(SysUser::getId));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (SysUser u : page.getRecords()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("realName", u.getRealName());
            m.put("phone", u.getPhone());
            m.put("avatar", u.getAvatar());
            m.put("roleCode", u.getRoleCode());
            m.put("roleName", ROLE_LABEL.getOrDefault(u.getRoleCode(), u.getRoleCode()));
            m.put("status", u.getStatus());
            m.put("lastLoginAt", u.getLastLoginAt());
            m.put("createTime", u.getCreateTime());
            rows.add(m);
        }
        return PageResult.of(rows, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Transactional
    public SysUser saveUser(Map<String, Object> body) {
        SysUser u = new SysUser();
        u.setId(Params.num(body.get("id")));
        u.setUsername(Params.str(body.get("username")));
        u.setRealName(Params.str(body.get("realName")));
        u.setPhone(Params.str(body.get("phone")));
        u.setRoleCode(Params.str(body.get("roleCode")));
        u.setAvatar(Params.str(body.get("avatar")));
        u.setStatus(Params.intVal(body.get("status"), 1));
        if (u.getId() == null) {
            if (u.getUsername() == null || u.getRoleCode() == null) {
                throw new BizException(400, "账号与角色不能为空");
            }
            long dup = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getUsername, u.getUsername()));
            if (dup > 0) {
                throw new BizException(400, "账号已存在");
            }
            u.setPassword(AuthService.encode("123456"));
            userMapper.insert(u);
        } else {
            userMapper.updateById(u);
        }
        return u;
    }

    public void setStatus(Long id, Integer status) {
        if (id.equals(LoginUser.id())) {
            throw new BizException(400, "不能禁用当前登录账号");
        }
        SysUser patch = new SysUser();
        patch.setId(id);
        patch.setStatus(status);
        userMapper.updateById(patch);
    }

    public void resetPassword(Long id) {
        SysUser patch = new SysUser();
        patch.setId(id);
        patch.setPassword(AuthService.encode("123456"));
        userMapper.updateById(patch);
    }

    /* ==================== 角色与菜单 ==================== */

    public List<Map<String, Object>> roles() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysRole r : roleMapper.selectList(Wrappers.<SysRole>lambdaQuery().orderByAsc(SysRole::getId))) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("code", r.getCode());
            m.put("name", r.getName());
            m.put("permissions", r.getPermissions());
            m.put("remark", r.getRemark());
            m.put("menuIds", roleMenuMapper.selectList(Wrappers.<SysRoleMenu>lambdaQuery()
                            .eq(SysRoleMenu::getRoleId, r.getId())).stream()
                    .map(SysRoleMenu::getMenuId).collect(Collectors.toList()));
            m.put("userCount", userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getRoleCode, r.getCode())));
            list.add(m);
        }
        return list;
    }

    /** 角色下的菜单 id 列表（分配菜单弹窗回显） */
    public List<Long> roleMenuIds(Long roleId) {
        return roleMenuMapper.selectList(Wrappers.<SysRoleMenu>lambdaQuery()
                        .eq(SysRoleMenu::getRoleId, roleId)).stream()
                .map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Transactional
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null) {
            return;
        }
        for (Long menuId : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            roleMenuMapper.insert(rm);
        }
    }

    /** 菜单树：includeHidden=true 时返回「菜单管理」节点（菜单管理页用），否则过滤掉（分配菜单用） */
    public List<Map<String, Object>> menuTree(boolean includeHidden) {
        List<SysMenu> all = menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId));
        List<SysMenu> visible = all.stream()
                .filter(m -> includeHidden || !"菜单管理".equals(m.getName()))
                .collect(Collectors.toList());
        Map<Long, Map<String, Object>> nodes = new LinkedHashMap<>();
        for (SysMenu m : visible) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", m.getId());
            node.put("parentId", m.getParentId());
            node.put("name", m.getName());
            node.put("path", m.getPath());
            node.put("icon", m.getIcon());
            node.put("type", m.getType());
            node.put("sort", m.getSort());
            node.put("visible", m.getVisible());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodes.put(m.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu m : visible) {
            Map<String, Object> node = nodes.get(m.getId());
            Long pid = m.getParentId() == null ? 0L : m.getParentId();
            if (pid == 0L || !nodes.containsKey(pid)) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) nodes.get(pid).get("children");
                children.add(node);
            }
        }
        return roots;
    }

    @Transactional
    public SysMenu saveMenu(Map<String, Object> body) {
        SysMenu m = new SysMenu();
        m.setId(Params.num(body.get("id")));
        m.setParentId(Params.num(body.get("parentId")));
        if (m.getParentId() == null) {
            m.setParentId(0L);
        }
        m.setName(Params.str(body.get("name")));
        m.setPath(Params.str(body.get("path")));
        m.setIcon(Params.str(body.get("icon")));
        m.setType(Params.intVal(body.get("type"), 1));
        m.setSort(Params.intVal(body.get("sort"), 99));
        m.setVisible(Params.intVal(body.get("visible"), 1));
        if (m.getName() == null) {
            throw new BizException(400, "菜单名称不能为空");
        }
        if (m.getId() == null) {
            menuMapper.insert(m);
        } else {
            menuMapper.updateById(m);
        }
        return m;
    }

    public void removeMenu(Long id) {
        long children = menuMapper.selectCount(Wrappers.<SysMenu>lambdaQuery().eq(SysMenu::getParentId, id));
        if (children > 0) {
            throw new BizException(400, "请先删除子菜单");
        }
        menuMapper.deleteById(id);
    }

    /* ==================== 操作日志 ==================== */

    public PageResult<Map<String, Object>> logPage(Map<String, Object> q) {
        String module = Params.str(q.get("module"));
        String keyword = Params.str(q.get("keyword"));
        Page<SysOperationLog> page = logMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<SysOperationLog>lambdaQuery()
                        .eq(module != null, SysOperationLog::getModule, module)
                        .and(keyword != null, w -> w.like(SysOperationLog::getAction, keyword)
                                .or().like(SysOperationLog::getRequestUri, keyword))
                        .orderByDesc(SysOperationLog::getId));
        Map<Long, String> users = new java.util.HashMap<>();
        for (SysUser u : userMapper.selectList(Wrappers.<SysUser>lambdaQuery())) {
            users.put(u.getId(), u.getRealName());
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (SysOperationLog l : page.getRecords()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("operatorName", users.getOrDefault(l.getOperatorId(), "—"));
            m.put("module", l.getModule());
            m.put("action", l.getAction());
            m.put("requestUri", l.getRequestUri());
            m.put("requestMethod", l.getRequestMethod());
            m.put("ip", l.getIp());
            m.put("costMs", l.getCostMs());
            m.put("createTime", l.getCreateTime());
            rows.add(m);
        }
        return PageResult.of(rows, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /* ==================== 字典 ==================== */

    /** 前端下拉统一取这里，保证与后端状态码一致（不用英文枚举入库） */
    public List<Map<String, Object>> dict(String type) {
        List<Map<String, Object>> list = new ArrayList<>();
        switch (type) {
            case "sport" -> {
                for (String s : List.of("篮球", "游泳", "跆拳道")) {
                    list.add(pair(s, s));
                }
            }
            case "courseStatus" -> {
                list.add(pair(0, "未开班"));
                list.add(pair(1, "招生中"));
                list.add(pair(2, "已满班"));
                list.add(pair(3, "已结课"));
            }
            case "enrollStatus" -> {
                list.add(pair(0, "待审核"));
                list.add(pair(1, "已通过"));
                list.add(pair(2, "已驳回"));
            }
            case "examStatus" -> {
                list.add(pair(0, "未开始"));
                list.add(pair(1, "报名中"));
                list.add(pair(2, "已结束"));
            }
            case "payStatus" -> {
                list.add(pair(0, "待缴费"));
                list.add(pair(1, "已缴费"));
            }
            case "resultStatus" -> {
                list.add(pair(0, "待考试"));
                list.add(pair(1, "已通过"));
                list.add(pair(2, "未通过"));
            }
            case "noticeStatus" -> {
                list.add(pair(0, "草稿"));
                list.add(pair(1, "已发布"));
                list.add(pair(2, "已下线"));
            }
            case "role" -> ROLE_LABEL.forEach((k, v) -> list.add(pair(k, v)));
            case "targetRole" -> {
                list.add(pair("ALL", "全体"));
                list.add(pair("PARENT", "家长"));
                list.add(pair("COACH", "教练"));
            }
            default -> {
            }
        }
        return list;
    }

    private Map<String, Object> pair(Object value, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("value", value);
        m.put("label", label);
        return m;
    }

    private long page(Map<String, Object> q) {
        return Math.max(1, Long.parseLong(String.valueOf(q.getOrDefault("page", "1"))));
    }

    private long size(Map<String, Object> q) {
        long s = Long.parseLong(String.valueOf(q.getOrDefault("size", "10")));
        return Math.min(Math.max(s, 1), 100);
    }
}
