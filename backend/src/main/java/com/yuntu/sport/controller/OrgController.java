package com.yuntu.sport.controller;

import com.yuntu.sport.common.OpLog;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.common.Result;
import com.yuntu.sport.entity.Course;
import com.yuntu.sport.entity.SportLevel;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.entity.SysMenu;
import com.yuntu.sport.entity.SysNotice;
import com.yuntu.sport.entity.SysUser;
import com.yuntu.sport.service.AdminService;
import com.yuntu.sport.service.CoachService;
import com.yuntu.sport.service.ExamService;
import com.yuntu.sport.service.OrgService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 机构后台接口（角色 ORG）：课程、级别、学员、报名、上课记录、考级、成绩、证书、教练、公告、系统设置。
 * 路径统一 /api/org/**，由 AuthInterceptor 先行拦截角色，写操作带 @OpLog 记审计。
 */
@RestController
@RequestMapping("/api/org")
public class OrgController {

    @Resource
    private OrgService orgService;
    @Resource
    private ExamService examService;
    @Resource
    private AdminService adminService;
    @Resource
    private CoachService coachService;

    /* ==================== 运营总览 ==================== */

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(orgService.dashboard());
    }

    /* ==================== 课程 ==================== */

    @GetMapping("/courses")
    public Result<PageResult<Map<String, Object>>> courses(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.coursePage(q));
    }

    @GetMapping("/course-options")
    public Result<List<Map<String, Object>>> courseOptions() {
        return Result.ok(orgService.courseOptions());
    }

    @PostMapping("/courses")
    @OpLog(module = "课程管理", action = "保存课程")
    public Result<Map<String, Object>> saveCourse(@RequestBody Map<String, Object> body) {
        Course c = orgService.saveCourse(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", c.getId());
        data.put("courseNo", c.getCourseNo());
        return Result.ok(data);
    }

    @DeleteMapping("/courses/{id}")
    @OpLog(module = "课程管理", action = "删除课程")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        orgService.removeCourse(id);
        return Result.ok();
    }

    /* ==================== 级别标准 ==================== */

    @GetMapping("/levels")
    public Result<PageResult<SportLevel>> levels(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.levelPage(q));
    }

    @GetMapping("/level-options")
    public Result<List<SportLevel>> levelOptions() {
        return Result.ok(orgService.levelOptions());
    }

    @PostMapping("/levels")
    @OpLog(module = "级别标准", action = "保存级别")
    public Result<Map<String, Object>> saveLevel(@RequestBody Map<String, Object> body) {
        SportLevel l = orgService.saveLevel(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", l.getId());
        return Result.ok(data);
    }

    @DeleteMapping("/levels/{id}")
    @OpLog(module = "级别标准", action = "删除级别")
    public Result<Void> deleteLevel(@PathVariable Long id) {
        orgService.removeLevel(id);
        return Result.ok();
    }

    /* ==================== 学员档案 ==================== */

    @GetMapping("/students")
    public Result<PageResult<Map<String, Object>>> students(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.studentPage(q));
    }

    @GetMapping("/students/{id}")
    public Result<Map<String, Object>> studentDetail(@PathVariable Long id) {
        return Result.ok(orgService.studentDetail(id));
    }

    @PostMapping("/students")
    @OpLog(module = "学员档案", action = "保存学员档案")
    public Result<Map<String, Object>> saveStudent(@RequestBody Map<String, Object> body) {
        Student s = orgService.saveStudent(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", s.getId());
        data.put("studentNo", s.getStudentNo());
        return Result.ok(data);
    }

    @GetMapping("/parent-options")
    public Result<List<Map<String, Object>>> parentOptions() {
        return Result.ok(orgService.parentOptions());
    }

    @GetMapping("/coach-options")
    public Result<List<Map<String, Object>>> coachOptions() {
        return Result.ok(orgService.coachOptions());
    }

    /* ==================== 课程报名 ==================== */

    @GetMapping("/enrolls")
    public Result<PageResult<Map<String, Object>>> enrolls(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.enrollPage(q));
    }

    @PutMapping("/enrolls/{id}/audit")
    @OpLog(module = "课程报名", action = "审核报名")
    public Result<Void> auditEnroll(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        orgService.auditEnroll(id, Params.intVal(body.get("pass"), 0) == 1, Params.str(body.get("remark")));
        return Result.ok();
    }

    /* ==================== 上课记录 ==================== */

    @GetMapping("/course-logs")
    public Result<PageResult<Map<String, Object>>> courseLogs(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.courseLogPage(q));
    }

    /* ==================== 考级 ==================== */

    @GetMapping("/exams")
    public Result<PageResult<Map<String, Object>>> exams(@RequestParam Map<String, Object> q) {
        return Result.ok(examService.examPage(q));
    }

    @GetMapping("/exam-options")
    public Result<List<Map<String, Object>>> examOptions() {
        return Result.ok(examService.examOptions());
    }

    @PostMapping("/exams")
    @OpLog(module = "考级安排", action = "保存考级场次")
    public Result<Map<String, Object>> saveExam(@RequestBody Map<String, Object> body) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", examService.saveExam(body).getId());
        return Result.ok(data);
    }

    @GetMapping("/scoring-list")
    public Result<List<Map<String, Object>>> scoringList(@RequestParam Long examId) {
        return Result.ok(examService.scoringList(examId));
    }

    @GetMapping("/applies")
    public Result<PageResult<Map<String, Object>>> applies(@RequestParam Map<String, Object> q) {
        return Result.ok(examService.applyPage(q));
    }

    @PutMapping("/applies/{id}/confirm-pay")
    @OpLog(module = "考级报名", action = "确认缴费")
    public Result<Void> confirmPay(@PathVariable Long id) {
        examService.pay(id);
        return Result.ok();
    }

    @GetMapping("/results")
    public Result<PageResult<Map<String, Object>>> results(@RequestParam Map<String, Object> q) {
        return Result.ok(examService.resultPage(q));
    }

    @PostMapping("/results")
    @OpLog(module = "成绩录入", action = "录入考级成绩")
    public Result<Map<String, Object>> score(@RequestBody Map<String, Object> body) {
        return Result.ok(examService.score(body));
    }

    @PostMapping("/results/{id}/issue-cert")
    @OpLog(module = "证书管理", action = "补发证书")
    public Result<Map<String, Object>> issueCert(@PathVariable Long id) {
        return Result.ok(examService.issueCert(id));
    }

    @GetMapping("/certs")
    public Result<PageResult<Map<String, Object>>> certs(@RequestParam Map<String, Object> q) {
        return Result.ok(examService.certPage(q));
    }

    /* ==================== 教练 ==================== */

    @GetMapping("/coaches")
    public Result<List<Map<String, Object>>> coaches() {
        return Result.ok(orgService.coachStats());
    }

    /* ==================== 公告 ==================== */

    @GetMapping("/notices")
    public Result<PageResult<SysNotice>> notices(@RequestParam Map<String, Object> q) {
        return Result.ok(orgService.noticePage(q));
    }

    @PostMapping("/notices")
    @OpLog(module = "公告管理", action = "保存公告")
    public Result<Map<String, Object>> saveNotice(@RequestBody Map<String, Object> body) {
        SysNotice n = orgService.saveNotice(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", n.getId());
        return Result.ok(data);
    }

    @DeleteMapping("/notices/{id}")
    @OpLog(module = "公告管理", action = "删除公告")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        orgService.removeNotice(id);
        return Result.ok();
    }

    /* ==================== 系统设置 ==================== */

    @GetMapping("/users")
    public Result<PageResult<Map<String, Object>>> users(@RequestParam Map<String, Object> q) {
        return Result.ok(adminService.userPage(q));
    }

    @PostMapping("/users")
    @OpLog(module = "用户管理", action = "保存用户")
    public Result<Map<String, Object>> saveUser(@RequestBody Map<String, Object> body) {
        SysUser u = adminService.saveUser(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", u.getId());
        return Result.ok(data);
    }

    @PutMapping("/users/{id}/status")
    @OpLog(module = "用户管理", action = "变更用户状态")
    public Result<Void> userStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.setStatus(id, Params.intVal(body.get("status"), 1));
        return Result.ok();
    }

    @PutMapping("/users/{id}/reset-password")
    @OpLog(module = "用户管理", action = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long id) {
        adminService.resetPassword(id);
        return Result.ok();
    }

    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(adminService.roles());
    }

    @GetMapping("/roles/{id}/menus")
    public Result<List<Long>> roleMenus(@PathVariable Long id) {
        return Result.ok(adminService.roleMenuIds(id));
    }

    @PutMapping("/roles/{id}/menus")
    @OpLog(module = "角色权限", action = "分配菜单")
    public Result<Void> saveRoleMenus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Object> raw = (List<Object>) body.get("menuIds");
        List<Long> ids = raw == null ? List.of() : raw.stream().map(o -> Long.valueOf(String.valueOf(o))).toList();
        adminService.saveRoleMenus(id, ids);
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<List<Map<String, Object>>> menus(@RequestParam(defaultValue = "true") boolean all) {
        return Result.ok(adminService.menuTree(all));
    }

    @PostMapping("/menus")
    @OpLog(module = "菜单管理", action = "保存菜单")
    public Result<Map<String, Object>> saveMenu(@RequestBody Map<String, Object> body) {
        SysMenu m = adminService.saveMenu(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", m.getId());
        return Result.ok(data);
    }

    @DeleteMapping("/menus/{id}")
    @OpLog(module = "菜单管理", action = "删除菜单")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        adminService.removeMenu(id);
        return Result.ok();
    }

    @GetMapping("/logs")
    public Result<PageResult<Map<String, Object>>> logs(@RequestParam Map<String, Object> q) {
        return Result.ok(adminService.logPage(q));
    }

    /** 机构端也能看到「今日课程」明细（工作台旁路用） */
    @GetMapping("/today-courses")
    public Result<Map<String, Object>> todayCourses(@RequestParam Long courseId) {
        return Result.ok(coachService.checkinSheet(courseId));
    }
}
