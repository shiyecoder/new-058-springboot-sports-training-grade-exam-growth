package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.JwtUtil;
import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.entity.SysMenu;
import com.yuntu.sport.entity.SysRoleMenu;
import com.yuntu.sport.entity.SysUser;
import com.yuntu.sport.mapper.SysMenuMapper;
import com.yuntu.sport.mapper.SysRoleMenuMapper;
import com.yuntu.sport.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 登录与账号：JWT 签发、当前人资料、菜单下发、改密改资料。
 *
 * 需求文档 5.2 公共接口 + 模板要求 8/14（菜单按角色动态获取、个人中心改资料改密码）。
 */
@Service
public class AuthService {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private JwtUtil jwtUtil;

    /** 登录：账号密码校验，返回 token + userInfo + permissions */
    public Map<String, Object> login(Map<String, Object> body) {
        String username = Params.str(body.get("username"));
        String password = Params.str(body.get("password"));
        if (username == null || password == null) {
            throw new BizException(400, "账号和密码不能为空");
        }
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, username).last("limit 1"));
        if (user == null || !ENCODER.matches(password, user.getPassword())) {
            throw new BizException(400, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "该账号已被禁用，请联系机构");
        }
        // 记录最后登录时间（不写审计日志，避免登录本身刷屏）
        SysUser patch = new SysUser();
        patch.setId(user.getId());
        patch.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(patch);

        String token = jwtUtil.create(user.getId(), user.getUsername(), user.getRealName(), user.getRoleCode());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userInfo", brief(user));
        data.put("permissions", permissions(user.getRoleCode()));
        return data;
    }

    /** 当前登录人资料 + 角色 + 权限点 */
    public Map<String, Object> profile() {
        SysUser user = userMapper.selectById(LoginUser.id());
        if (user == null) {
            throw new BizException(401, "账号不存在");
        }
        Map<String, Object> data = brief(user);
        data.put("permissions", permissions(user.getRoleCode()));
        return data;
    }

    /** 修改本人资料（头像上传后右上角同步显示，前端刷新 store 即可） */
    public void updateProfile(Map<String, Object> body) {
        SysUser patch = new SysUser();
        patch.setId(LoginUser.id());
        patch.setRealName(Params.str(body.get("realName")));
        patch.setPhone(Params.str(body.get("phone")));
        patch.setAvatar(Params.str(body.get("avatar")));
        userMapper.updateById(patch);
    }

    /** 修改密码：校验原密码，成功后前端清令牌重新登录 */
    public void changePassword(Map<String, Object> body) {
        String oldPwd = Params.str(body.get("oldPassword"));
        String newPwd = Params.str(body.get("newPassword"));
        if (newPwd == null || newPwd.length() < 6) {
            throw new BizException(400, "新密码至少 6 位");
        }
        SysUser user = userMapper.selectById(LoginUser.id());
        if (user == null || oldPwd == null || !ENCODER.matches(oldPwd, user.getPassword())) {
            throw new BizException(400, "原密码不正确");
        }
        SysUser patch = new SysUser();
        patch.setId(user.getId());
        patch.setPassword(ENCODER.encode(newPwd));
        userMapper.updateById(patch);
    }

    /**
     * 当前角色的菜单树（需求 8：菜单按角色权限动态获取）。
     * 机构与教练用后台框架，家长门户的导航写死在前端（只有 6 个固定入口）。
     */
    public List<Map<String, Object>> menus() {
        String role = LoginUser.role();
        Map<String, Long> roleIds = new HashMap<>();
        roleIds.put("ORG", 1L);
        roleIds.put("COACH", 2L);
        roleIds.put("PARENT", 3L);
        Long roleId = roleIds.get(role);
        if (roleId == null) {
            return new ArrayList<>();
        }
        List<Long> menuIds = roleMenuMapper.selectList(Wrappers.<SysRoleMenu>lambdaQuery()
                        .eq(SysRoleMenu::getRoleId, roleId)).stream()
                .map(SysRoleMenu::getMenuId).collect(Collectors.toList());
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysMenu> all = menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .in(SysMenu::getId, menuIds).eq(SysMenu::getVisible, 1)
                // 模板要求 12：菜单管理本身不外露，只保留后台能力
                .ne(SysMenu::getName, "菜单管理")
                .orderByAsc(SysMenu::getSort));
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        for (SysMenu m : all) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", m.getId());
            node.put("name", m.getName());
            node.put("path", m.getPath());
            node.put("icon", m.getIcon());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodeMap.put(m.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (SysMenu m : all) {
            Map<String, Object> node = nodeMap.get(m.getId());
            Long pid = m.getParentId() == null ? 0L : m.getParentId();
            if (pid == 0L || !nodeMap.containsKey(pid)) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) nodeMap.get(pid).get("children");
                children.add(node);
            }
        }
        return roots;
    }

    private List<String> permissions(String roleCode) {
        if ("ORG".equals(roleCode)) {
            return List.of("org:*");
        }
        if ("COACH".equals(roleCode)) {
            return List.of("coach:student", "coach:checkin", "coach:score");
        }
        return List.of("parent:read", "parent:apply");
    }

    private Map<String, Object> brief(SysUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("realName", u.getRealName());
        m.put("phone", u.getPhone());
        m.put("avatar", u.getAvatar());
        m.put("roleCode", u.getRoleCode());
        m.put("status", u.getStatus());
        m.put("lastLoginAt", u.getLastLoginAt());
        return m;
    }

    /** 供其它 Service 复用的密码加密 */
    public static String encode(String raw) {
        return ENCODER.encode(raw);
    }

    /** 菜单排序稳定性：先按 sort，再按 id */
    @SuppressWarnings("unused")
    private Comparator<SysMenu> bySort() {
        return Comparator.comparing(SysMenu::getSort, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(SysMenu::getId);
    }
}
