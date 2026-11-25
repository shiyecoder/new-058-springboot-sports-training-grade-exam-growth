package com.yuntu.sport.controller;

import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.OpLog;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Result;
import com.yuntu.sport.service.AuthService;
import com.yuntu.sport.service.CoachService;
import com.yuntu.sport.service.ExamService;
import com.yuntu.sport.service.FileService;
import com.yuntu.sport.service.ParentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 教练工作台接口（角色 COACH）：我的学员、点名打卡、我的记录、考级评定。
 */
@RestController
@RequestMapping("/api/coach")
public class CoachController {

    @Resource
    private CoachService coachService;
    @Resource
    private ExamService examService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(coachService.dashboard());
    }

    @GetMapping("/students")
    public Result<PageResult<Map<String, Object>>> students(@RequestParam Map<String, Object> q) {
        return Result.ok(coachService.studentPage(q));
    }

    /** 点名表：课程 + 学员 + 本周出勤 */
    @GetMapping("/checkin-sheet")
    public Result<Map<String, Object>> checkinSheet(@RequestParam Long courseId) {
        return Result.ok(coachService.checkinSheet(courseId));
    }

    @PostMapping("/course-log")
    @OpLog(module = "上课打卡", action = "提交点名")
    public Result<Map<String, Object>> submit(@RequestBody Map<String, Object> body) {
        return Result.ok(coachService.submitCheckin(body));
    }

    @GetMapping("/logs")
    public Result<PageResult<Map<String, Object>>> logs(@RequestParam Map<String, Object> q) {
        return Result.ok(coachService.logPage(q));
    }

    @GetMapping("/scoring-exams")
    public Result<List<Map<String, Object>>> scoringExams() {
        return Result.ok(coachService.scoringExams());
    }

    @PostMapping("/score")
    @OpLog(module = "考级评定", action = "录入评定成绩")
    public Result<Map<String, Object>> score(@RequestBody Map<String, Object> body) {
        return Result.ok(examService.score(body));
    }
}
