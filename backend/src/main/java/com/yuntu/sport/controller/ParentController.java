package com.yuntu.sport.controller;

import com.yuntu.sport.common.OpLog;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.common.Result;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.entity.SysNotice;
import com.yuntu.sport.service.ParentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 家长门户接口（角色 PARENT）：我的孩子、成长档案、课时记录、选课、考级报名与缴费、成绩证书。
 *
 * 所有涉及 studentId 的接口都会在 Service 层校验 parent_id，防止越权查看别人家孩子。
 */
@RestController
@RequestMapping("/api/parent")
public class ParentController {

    @Resource
    private ParentService parentService;

    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        return Result.ok(parentService.home());
    }

    @GetMapping("/students")
    public Result<List<Student>> students() {
        return Result.ok(parentService.myChildren());
    }

    @PostMapping("/students")
    @OpLog(module = "学员档案", action = "家长为孩子建档")
    public Result<Map<String, Object>> addChild(@RequestBody Map<String, Object> body) {
        Student s = parentService.addChild(body);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", s.getId());
        data.put("studentNo", s.getStudentNo());
        return Result.ok(data);
    }

    @GetMapping("/growth/{studentId}")
    public Result<Map<String, Object>> growth(@PathVariable Long studentId) {
        return Result.ok(parentService.growth(studentId));
    }

    @GetMapping("/logs")
    public Result<PageResult<Map<String, Object>>> logs(@RequestParam Map<String, Object> q) {
        Long studentId = Params.num(q.get("studentId"));
        return Result.ok(parentService.logPage(q, studentId));
    }

    @GetMapping("/courses")
    public Result<List<Map<String, Object>>> courses(@RequestParam(required = false) String sport,
                                                     @RequestParam(required = false) Integer levelNo) {
        return Result.ok(parentService.courses(sport, levelNo));
    }

    @PostMapping("/enroll")
    @OpLog(module = "课程报名", action = "提交课程报名")
    public Result<Map<String, Object>> enroll(@RequestBody Map<String, Object> body) {
        return Result.ok(parentService.enroll(Params.num(body.get("courseId")), Params.num(body.get("studentId"))));
    }

    @GetMapping("/enrolls")
    public Result<List<Map<String, Object>>> enrolls() {
        return Result.ok(parentService.myEnrolls());
    }

    @GetMapping("/exams")
    public Result<Map<String, Object>> exams(@RequestParam(required = false) Long studentId) {
        return Result.ok(parentService.examPage(studentId));
    }

    @PostMapping("/apply")
    @OpLog(module = "考级报名", action = "提交考级报名")
    public Result<Map<String, Object>> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(parentService.apply(Params.num(body.get("examId")), Params.num(body.get("studentId"))));
    }

    @PostMapping("/pay/{applyId}")
    @OpLog(module = "考级报名", action = "考级缴费")
    public Result<Void> pay(@PathVariable Long applyId) {
        parentService.pay(applyId);
        return Result.ok();
    }

    @GetMapping("/applies")
    public Result<List<Map<String, Object>>> applies() {
        return Result.ok(parentService.applyList(null));
    }

    @GetMapping("/results")
    public Result<Map<String, Object>> results(@RequestParam(required = false) Long studentId) {
        return Result.ok(parentService.results(studentId));
    }

    @GetMapping("/notices")
    public Result<List<SysNotice>> notices() {
        return Result.ok(parentService.notices());
    }
}
