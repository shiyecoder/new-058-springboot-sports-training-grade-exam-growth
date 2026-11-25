package com.yuntu.sport.controller;

import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.Result;
import com.yuntu.sport.entity.SysNotice;
import com.yuntu.sport.service.AdminService;
import com.yuntu.sport.service.AuthService;
import com.yuntu.sport.service.ExamService;
import com.yuntu.sport.service.FileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.yuntu.sport.service.OrgService;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录与公共接口：登录 / 退出 / 当前人资料 / 改密 / 菜单、字典、公告、上传、证书验真。
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    @Resource
    private AuthService authService;
    @Resource
    private AdminService adminService;
    @Resource
    private ExamService examService;
    @Resource
    private OrgService orgService;
    @Resource
    private FileService fileService;

    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        return Result.ok(authService.login(body));
    }

    /** 无状态令牌：退出登录由前端清令牌，这里保留接口以便前端统一调用 */
    @PostMapping("/auth/logout")
    public Result<Void> logout() {
        return Result.ok();
    }

    @GetMapping("/auth/profile")
    public Result<Map<String, Object>> profile() {
        return Result.ok(authService.profile());
    }

    @PutMapping("/auth/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> body) {
        authService.updateProfile(body);
        return Result.ok();
    }

    @PutMapping("/auth/password")
    public Result<Void> password(@RequestBody Map<String, Object> body) {
        authService.changePassword(body);
        return Result.ok();
    }

    @GetMapping("/auth/menus")
    public Result<List<Map<String, Object>>> menus() {
        return Result.ok(authService.menus());
    }

    @GetMapping("/auth/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("ok", true);
        data.put("app", "sport-grade");
        return Result.ok(data);
    }

    @GetMapping("/dict/{type}")
    public Result<List<Map<String, Object>>> dict(@PathVariable String type) {
        return Result.ok(adminService.dict(type));
    }

    /** 公开公告分页（登录页 / 门户均可读） */
    @GetMapping("/notice/list")
    public Result<com.yuntu.sport.common.PageResult<SysNotice>> notices(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.publicNoticePage(q));
    }

    /** 证书在线验真（需求 3.4 规则 3） */
    @GetMapping("/cert/verify/{certNo}")
    public Result<Map<String, Object>> verify(@PathVariable String certNo) {
        return Result.ok(examService.verify(certNo));
    }

    /** 通用上传：返回 { fileId, url } */
    @PostMapping("/file/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(required = false) String bizType) {
        return Result.ok(fileService.upload(file, bizType));
    }

    /** 首页概览（未登录也能看的三块数字） */
    @GetMapping("/home/summary")
    public Result<Map<String, Object>> summary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentCount", 486);
        data.put("venueCount", 3);
        data.put("certCount", 942);
        data.put("sports", List.of("篮球", "游泳", "跆拳道"));
        return Result.ok(data);
    }

    /** 当前登录人（前端调试用） */
    @GetMapping("/auth/whoami")
    public Result<Map<String, Object>> whoami() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", LoginUser.id());
        data.put("role", LoginUser.role());
        data.put("name", LoginUser.realName());
        return Result.ok(data);
    }
}
