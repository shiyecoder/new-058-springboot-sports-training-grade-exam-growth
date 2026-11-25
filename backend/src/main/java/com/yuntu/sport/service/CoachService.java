package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.entity.Course;
import com.yuntu.sport.entity.CourseLog;
import com.yuntu.sport.entity.Exam;
import com.yuntu.sport.entity.ExamApply;
import com.yuntu.sport.entity.ExamResult;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.mapper.CourseLogMapper;
import com.yuntu.sport.mapper.CourseMapper;
import com.yuntu.sport.mapper.ExamApplyMapper;
import com.yuntu.sport.mapper.ExamMapper;
import com.yuntu.sport.mapper.ExamResultMapper;
import com.yuntu.sport.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教练工作台：我的学员、上课打卡（点名 + 评语）、考级评定名单。
 *
 * 打卡是本系统的数据源头：一次点名写入 N 条 course_log，并把课时累加到 student.total_hours，
 * 家长的成长档案、报考校验、机构看板的课时统计全部由这里驱动。
 */
@Service
public class CoachService {

    @Resource
    private StudentMapper studentMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private CourseLogMapper logMapper;
    @Resource
    private ExamMapper examMapper;
    @Resource
    private ExamApplyMapper applyMapper;
    @Resource
    private ExamResultMapper resultMapper;
    @Resource
    private Refs refs;

    /* ==================== 工作台 ==================== */

    public Map<String, Object> dashboard() {
        Long me = LoginUser.id();
        List<Student> students = myStudentList();
        List<CourseLog> logs = logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getCoachId, me));
        YearMonth thisMonth = YearMonth.from(LocalDate.now());
        int monthHours = logs.stream()
                .filter(l -> l.getClassDate() != null && YearMonth.from(l.getClassDate()).equals(thisMonth))
                .map(l -> l.getHours() == null ? BigDecimal.ZERO : l.getHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add).intValue();

        // 待填评语：近 7 天里评语为空的上课记录
        long pendingComments = logMapper.selectCount(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getCoachId, me)
                .ge(CourseLog::getClassDate, LocalDate.now().minusDays(7))
                .and(w -> w.isNull(CourseLog::getComment).or().eq(CourseLog::getComment, "")));

        // 待评定：我负责项目下、已缴费且未出成绩的考级报名
        List<Course> myCourses = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                .eq(Course::getCoachId, me));
        List<String> sports = myCourses.stream().map(Course::getSport).distinct().collect(Collectors.toList());
        long pendingScores = 0;
        long passTotal = 0;
        long passOk = 0;
        Map<Long, Student> allStudents = refs.students();
        for (Exam e : examMapper.selectList(Wrappers.<Exam>lambdaQuery()
                .in(!sports.isEmpty(), Exam::getSport, sports))) {
            for (ExamApply a : applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery()
                    .eq(ExamApply::getExamId, e.getId()).eq(ExamApply::getPayStatus, 1))) {
                Student s = allStudents.get(a.getStudentId());
                if (s == null || !me.equals(s.getCoachId())) {
                    continue;
                }
                long done = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                        .eq(ExamResult::getExamId, e.getId()).eq(ExamResult::getStudentId, s.getId()));
                if (done == 0) {
                    pendingScores++;
                }
            }
        }
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery())) {
            Student s = allStudents.get(r.getStudentId());
            if (s == null || !me.equals(s.getCoachId())) {
                continue;
            }
            passTotal++;
            if (r.getPassed() != null && r.getPassed() == 1) {
                passOk++;
            }
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("studentCount", students.size());
        stats.put("courseCount", myCourses.size());
        stats.put("pendingComments", pendingComments);
        stats.put("pendingScores", pendingScores);
        stats.put("monthHours", monthHours);
        stats.put("passRate", passTotal == 0 ? 0 : Math.round(passOk * 1000.0 / passTotal) / 10.0);

        // 近 6 个月课时
        List<String> months = new ArrayList<>();
        List<Integer> hoursTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = thisMonth.minusMonths(i);
            months.add(ym.getMonthValue() + "月");
            hoursTrend.add(logs.stream()
                    .filter(l -> l.getClassDate() != null && YearMonth.from(l.getClassDate()).equals(ym))
                    .map(l -> l.getHours() == null ? BigDecimal.ZERO : l.getHours())
                    .reduce(BigDecimal.ZERO, BigDecimal::add).intValue());
        }

        // 学员级别分布
        Map<Integer, Long> byLevel = students.stream()
                .collect(Collectors.groupingBy(s -> s.getCurrentLevel() == null ? 0 : s.getCurrentLevel(),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> levelShare = new ArrayList<>();
        byLevel.forEach((k, v) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", k == 0 ? "未定级" : Refs.levelName(k));
            m.put("value", v);
            levelShare.add(m);
        });

        // 我名下学员的考级通过率（按场次）
        List<Exam> exams = examMapper.selectList(Wrappers.<Exam>lambdaQuery()
                .in(!sports.isEmpty(), Exam::getSport, sports)
                .le(Exam::getExamDate, LocalDate.now())
                .orderByDesc(Exam::getExamDate).last("limit 6"));
        List<String> rateLabels = new ArrayList<>();
        List<Integer> passRates = new ArrayList<>();
        for (int i = exams.size() - 1; i >= 0; i--) {
            Exam e = exams.get(i);
            List<ExamResult> rs = new ArrayList<>();
            for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                    .eq(ExamResult::getExamId, e.getId()))) {
                Student s = allStudents.get(r.getStudentId());
                if (s != null && me.equals(s.getCoachId())) {
                    rs.add(r);
                }
            }
            rateLabels.add(e.getExamDate().toString().substring(5));
            if (rs.isEmpty()) {
                passRates.add(0);
            } else {
                long pass = rs.stream().filter(r -> r.getPassed() != null && r.getPassed() == 1).count();
                passRates.add((int) Math.round(pass * 100.0 / rs.size()));
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats);
        data.put("months", months);
        data.put("hoursTrend", hoursTrend);
        data.put("levelShare", levelShare);
        data.put("rateLabels", rateLabels);
        data.put("passRates", passRates);
        data.put("courses", myCourses.stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("sport", c.getSport());
            m.put("levelNo", c.getLevelNo());
            m.put("levelName", Refs.levelName(c.getLevelNo()));
            m.put("venue", c.getVenue());
            m.put("weeks", c.getWeeks());
            m.put("hoursPerWeek", c.getHoursPerWeek());
            m.put("studentCount", students.stream().filter(s -> c.getId().equals(s.getCourseId())).count());
            return m;
        }).collect(Collectors.toList()));
        return data;
    }

    /* ==================== 我的学员 ==================== */

    public List<Student> myStudentList() {
        return studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                .eq(Student::getCoachId, LoginUser.id())
                .orderByAsc(Student::getId));
    }

    public PageResult<Map<String, Object>> studentPage(Map<String, Object> q) {
        String keyword = Params.str(q.get("keyword"));
        Integer levelNo = Params.intVal(q.get("levelNo"), null);
        Long courseId = Params.num(q.get("courseId"));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Student s : myStudentList()) {
            if (keyword != null && !s.getName().contains(keyword) && !s.getStudentNo().contains(keyword)) {
                continue;
            }
            if (levelNo != null && !levelNo.equals(s.getCurrentLevel())) {
                continue;
            }
            if (courseId != null && !courseId.equals(s.getCourseId())) {
                continue;
            }
            rows.add(studentCard(s));
        }
        return slice(rows, q);
    }

    /** 单节课的点名表：课程学员 + 本周出勤情况 */
    public Map<String, Object> checkinSheet(Long courseId) {
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException(404, "课程不存在");
        }
        if (!LoginUser.id().equals(c.getCoachId())) {
            throw new BizException(403, "只能为自己带的课程点名");
        }
        LocalDate weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Student s : studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                .eq(Student::getCourseId, courseId).orderByAsc(Student::getId))) {
            long weekCount = logMapper.selectCount(Wrappers.<CourseLog>lambdaQuery()
                    .eq(CourseLog::getStudentId, s.getId())
                    .ge(CourseLog::getClassDate, weekStart));
            Map<String, Object> m = studentCard(s);
            m.put("weekCount", weekCount);
            rows.add(m);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("course", c);
        data.put("students", rows);
        return data;
    }

    /**
     * 提交点名：逐条写上课记录并累加课时。
     * body: { courseId, classDate, startTime, hours, skills, items: [{studentId, present, comment}] }
     */
    @Transactional
    public Map<String, Object> submitCheckin(Map<String, Object> body) {
        Long courseId = Params.num(body.get("courseId"));
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException(404, "课程不存在");
        }
        if (!LoginUser.id().equals(c.getCoachId())) {
            throw new BizException(403, "只能为自己带的课程点名");
        }
        LocalDate classDate = Params.date(body.get("classDate"));
        if (classDate == null) {
            throw new BizException(400, "上课日期不能为空");
        }
        BigDecimal hours = Params.decimal(body.get("hours"), "2.0");
        if (hours.compareTo(BigDecimal.ZERO) <= 0 || hours.compareTo(new BigDecimal("8")) > 0) {
            throw new BizException(400, "单次课时需在 0-8 之间");
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        if (items == null || items.isEmpty()) {
            throw new BizException(400, "请至少勾选一名出勤学员");
        }
        int saved = 0;
        int present = 0;
        for (Map<String, Object> item : items) {
            Long studentId = Params.num(item.get("studentId"));
            boolean ok = item.get("present") == null || Boolean.parseBoolean(String.valueOf(item.get("present")));
            if (!ok) {
                continue;
            }
            Student s = studentMapper.selectById(studentId);
            if (s == null || !courseId.equals(s.getCourseId())) {
                throw new BizException(400, "学员与课程不匹配");
            }
            CourseLog log = new CourseLog();
            log.setStudentId(studentId);
            log.setCourseId(courseId);
            log.setClassDate(classDate);
            log.setStartTime(Params.str(body.get("startTime")));
            log.setHours(hours);
            log.setSkills(Params.str(body.get("skills")));
            log.setComment(Params.str(item.get("comment")));
            log.setCoachId(LoginUser.id());
            logMapper.insert(log);
            saved++;

            Student patch = new Student();
            patch.setId(studentId);
            patch.setTotalHours((s.getTotalHours() == null ? 0 : s.getTotalHours()) + hours.intValue());
            studentMapper.updateById(patch);
            present++;
        }
        if (saved == 0) {
            throw new BizException(400, "没有勾选出勤学员");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("saved", saved);
        data.put("present", present);
        return data;
    }

    public PageResult<Map<String, Object>> logPage(Map<String, Object> q) {
        Map<Long, Student> students = refs.students();
        Map<Long, Course> courses = refs.courses();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CourseLog l : logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getCoachId, LoginUser.id())
                .orderByDesc(CourseLog::getClassDate).orderByDesc(CourseLog::getId))) {
            Student s = students.get(l.getStudentId());
            Course c = courses.get(l.getCourseId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("classDate", l.getClassDate());
            m.put("studentName", s == null ? "—" : s.getName());
            m.put("courseName", c == null ? "—" : c.getName());
            m.put("hours", l.getHours());
            m.put("skills", l.getSkills());
            m.put("comment", l.getComment());
            rows.add(m);
        }
        return slice(rows, q);
    }

    /** 我的考级评定场次（我负责项目的场次，按日期倒序） */
    public List<Map<String, Object>> scoringExams() {
        List<Course> myCourses = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                .eq(Course::getCoachId, LoginUser.id()));
        List<String> sports = myCourses.stream().map(Course::getSport).distinct().collect(Collectors.toList());
        if (sports.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, Student> students = refs.students();
        Map<Long, String> users = refs.userNames();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Exam e : examMapper.selectList(Wrappers.<Exam>lambdaQuery()
                .in(Exam::getSport, sports).orderByDesc(Exam::getExamDate))) {
            long mine = students.values().stream()
                    .filter(s -> LoginUser.id().equals(s.getCoachId()) && e.getSport().equals(s.getSport()))
                    .count();
            List<Map<String, Object>> rows = new ArrayList<>();
            for (ExamApply a : applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery()
                    .eq(ExamApply::getExamId, e.getId()).eq(ExamApply::getPayStatus, 1))) {
                Student s = students.get(a.getStudentId());
                if (s == null || !LoginUser.id().equals(s.getCoachId())) {
                    continue;
                }
                long done = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                        .eq(ExamResult::getExamId, e.getId()).eq(ExamResult::getStudentId, s.getId()));
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("applyId", a.getId());
                m.put("studentId", s.getId());
                m.put("studentName", s.getName());
                m.put("studentNo", s.getStudentNo());
                m.put("currentLevel", s.getCurrentLevel());
                m.put("totalHours", s.getTotalHours());
                m.put("scored", done > 0);
                rows.add(m);
            }
            // 只列出「我名下有已缴费考生」的场次，避免整页都是空表
            if (rows.isEmpty()) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("examNo", e.getExamNo());
            m.put("sport", e.getSport());
            m.put("levelNo", e.getLevelNo());
            m.put("levelText", e.getSport() + Refs.levelName(e.getLevelNo()));
            m.put("examDate", e.getExamDate());
            m.put("venue", e.getVenue());
            m.put("examinerName", users.getOrDefault(e.getExaminerId(), "—"));
            m.put("status", e.getStatus());
            m.put("candidates", rows);
            m.put("myStudents", mine);
            list.add(m);
        }
        return list;
    }

    private Map<String, Object> studentCard(Student s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("studentNo", s.getStudentNo());
        m.put("name", s.getName());
        m.put("gender", s.getGender());
        m.put("birthDate", s.getBirthDate());
        m.put("age", s.getBirthDate() == null ? null
                : java.time.Period.between(s.getBirthDate(), LocalDate.now()).getYears());
        m.put("sport", s.getSport());
        m.put("levelNo", s.getCurrentLevel());
        m.put("levelName", s.getCurrentLevel() == null || s.getCurrentLevel() == 0
                ? "未定级" : Refs.levelName(s.getCurrentLevel()));
        m.put("totalHours", s.getTotalHours());
        m.put("avatar", s.getAvatar());
        m.put("courseId", s.getCourseId());
        Course c = s.getCourseId() == null ? null : courseMapper.selectById(s.getCourseId());
        m.put("courseName", c == null ? "—" : c.getName());
        return m;
    }

    private <T> PageResult<T> slice(List<T> rows, Map<String, Object> q) {
        long page = Math.max(1, Long.parseLong(String.valueOf(q.getOrDefault("page", "1"))));
        long size = Math.min(Math.max(Long.parseLong(String.valueOf(q.getOrDefault("size", "10"))), 1), 100);
        int from = (int) Math.min((page - 1) * size, rows.size());
        int to = (int) Math.min(from + size, rows.size());
        return PageResult.of(new ArrayList<>(rows.subList(from, to)), rows.size(), page, size);
    }
}
