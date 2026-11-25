package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.NoGen;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.entity.Course;
import com.yuntu.sport.entity.CourseEnroll;
import com.yuntu.sport.entity.CourseLog;
import com.yuntu.sport.entity.Exam;
import com.yuntu.sport.entity.ExamApply;
import com.yuntu.sport.entity.ExamResult;
import com.yuntu.sport.entity.SportLevel;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.entity.StudentPhoto;
import com.yuntu.sport.entity.SysNotice;
import com.yuntu.sport.entity.SysUser;
import com.yuntu.sport.mapper.CourseEnrollMapper;
import com.yuntu.sport.mapper.CourseLogMapper;
import com.yuntu.sport.mapper.CourseMapper;
import com.yuntu.sport.mapper.ExamApplyMapper;
import com.yuntu.sport.mapper.ExamMapper;
import com.yuntu.sport.mapper.ExamResultMapper;
import com.yuntu.sport.mapper.SportLevelMapper;
import com.yuntu.sport.mapper.StudentMapper;
import com.yuntu.sport.mapper.StudentPhotoMapper;
import com.yuntu.sport.mapper.SysNoticeMapper;
import com.yuntu.sport.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 机构后台业务：课程、级别标准、学员档案、课程报名、上课记录、教练统计与运营看板。
 *
 * 看板里所有数字都从库里现算（不写死），保证换一批种子数据后仍然自洽。
 */
@Service
public class OrgService {

    /** 课程状态：0 未开班 1 招生中 2 已满班 3 已结课 */
    public static final int COURSE_DRAFT = 0;
    public static final int COURSE_OPEN = 1;
    public static final int COURSE_FULL = 2;
    public static final int COURSE_CLOSED = 3;

    /** 课程报名状态：0 待审核 1 已通过 2 已驳回 */
    public static final int ENROLL_WAIT = 0;
    public static final int ENROLL_PASS = 1;
    public static final int ENROLL_REJECT = 2;

    @Resource
    private CourseMapper courseMapper;
    @Resource
    private SportLevelMapper levelMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private CourseEnrollMapper enrollMapper;
    @Resource
    private CourseLogMapper logMapper;
    @Resource
    private StudentPhotoMapper photoMapper;
    @Resource
    private ExamMapper examMapper;
    @Resource
    private ExamApplyMapper applyMapper;
    @Resource
    private ExamResultMapper resultMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysNoticeMapper noticeMapper;
    @Resource
    private Refs refs;

    /* ==================== 运营总览 ==================== */

    public Map<String, Object> dashboard() {
        LocalDate today = LocalDate.now();
        YearMonth thisMonth = YearMonth.from(today);
        Map<Long, Student> students = refs.students();
        List<CourseLog> logs = logMapper.selectList(Wrappers.<CourseLog>lambdaQuery());

        int monthHours = logs.stream()
                .filter(l -> l.getClassDate() != null && YearMonth.from(l.getClassDate()).equals(thisMonth))
                .map(l -> l.getHours() == null ? BigDecimal.ZERO : l.getHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add).intValue();

        long pendingEnrolls = enrollMapper.selectCount(Wrappers.<CourseEnroll>lambdaQuery()
                .eq(CourseEnroll::getStatus, ENROLL_WAIT));
        long monthExams = examMapper.selectCount(Wrappers.<Exam>lambdaQuery()
                .ge(Exam::getExamDate, thisMonth.atDay(1))
                .le(Exam::getExamDate, thisMonth.atEndOfMonth()));
        long pendingCerts = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getPassed, 1).isNull(ExamResult::getCertNo));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("studentCount", students.size());
        stats.put("monthHours", monthHours);
        stats.put("pendingEnrolls", pendingEnrolls);
        stats.put("monthExams", monthExams);
        stats.put("pendingCerts", pendingCerts);
        stats.put("hourReady", hourReadyCount(students));

        // 近 6 个月课时
        List<String> months = new ArrayList<>();
        List<Integer> hoursTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = thisMonth.minusMonths(i);
            months.add(ym.getMonthValue() + "月");
            int sum = logs.stream()
                    .filter(l -> l.getClassDate() != null && YearMonth.from(l.getClassDate()).equals(ym))
                    .map(l -> l.getHours() == null ? BigDecimal.ZERO : l.getHours())
                    .reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
            hoursTrend.add(sum);
        }

        Map<String, Long> sportShare = students.values().stream()
                .collect(Collectors.groupingBy(Student::getSport, LinkedHashMap::new, Collectors.counting()));

        // 近 6 场考级通过率
        List<Exam> lastExams = examMapper.selectList(Wrappers.<Exam>lambdaQuery()
                .le(Exam::getExamDate, today).orderByDesc(Exam::getExamDate).last("limit 6"));
        List<String> rateLabels = new ArrayList<>();
        List<Integer> passRates = new ArrayList<>();
        for (int i = lastExams.size() - 1; i >= 0; i--) {
            Exam e = lastExams.get(i);
            List<ExamResult> rs = resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                    .eq(ExamResult::getExamId, e.getId()));
            rateLabels.add(e.getExamDate().toString().substring(5));
            if (rs.isEmpty()) {
                passRates.add(0);
            } else {
                long pass = rs.stream().filter(r -> r.getPassed() != null && r.getPassed() == 1).count();
                passRates.add((int) Math.round(pass * 100.0 / rs.size()));
            }
        }

        // 各场馆在读人数（按课程场馆归集）
        Map<Long, Course> courses = refs.courses();
        Map<String, Long> venueCount = new LinkedHashMap<>();
        for (Student s : students.values()) {
            Course c = courses.get(s.getCourseId());
            String venue = c == null || c.getVenue() == null ? "未分配" : c.getVenue();
            venueCount.merge(venue, 1L, Long::sum);
        }

        // 课时达标进度（累计课时最多的 4 位）
        Map<String, SportLevel> levels = refs.levels();
        List<Student> top = students.values().stream()
                .sorted(Comparator.comparing(Student::getTotalHours, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(4).collect(Collectors.toList());
        List<Map<String, Object>> progress = new ArrayList<>();
        for (Student s : top) {
            SportLevel next = levels.get(s.getSport() + "-" + (s.getCurrentLevel() + 1));
            int need = next == null ? 0 : next.getMinHours();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", s.getName());
            m.put("hours", s.getTotalHours());
            m.put("need", need);
            m.put("percent", need == 0 ? 100 : Math.min(100, (int) Math.round((s.getTotalHours() * 100.0) / need)));
            progress.add(m);
        }

        // 教练带训量（近 30 天）
        List<Map<String, Object>> coaches = coachStats();
        List<Map<String, Object>> coachHours = new ArrayList<>();
        for (int i = 0; i < Math.min(5, coaches.size()); i++) {
            Map<String, Object> c = coaches.get(i);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", c.get("name"));
            m.put("hours", c.get("monthHours"));
            coachHours.add(m);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats);
        data.put("months", months);
        data.put("hoursTrend", hoursTrend);
        data.put("sportShare", toPairs(sportShare));
        data.put("rateLabels", rateLabels);
        data.put("passRates", passRates);
        data.put("venueShare", toPairs(venueCount));
        data.put("progress", progress);
        data.put("coachHours", coachHours);
        return data;
    }

    private long hourReadyCount(Map<Long, Student> students) {
        Map<String, SportLevel> levels = refs.levels();
        long n = 0;
        for (Student s : students.values()) {
            SportLevel next = levels.get(s.getSport() + "-" + (s.getCurrentLevel() + 1));
            if (next != null && s.getTotalHours() != null && s.getTotalHours() >= next.getMinHours()) {
                n++;
            }
        }
        return n;
    }

    private List<Map<String, Object>> toPairs(Map<String, Long> src) {
        List<Map<String, Object>> list = new ArrayList<>();
        src.forEach((k, v) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", k);
            m.put("value", v);
            list.add(m);
        });
        return list;
    }

    /* ==================== 课程 ==================== */

    public PageResult<Map<String, Object>> coursePage(Map<String, Object> q) {
        String sport = Params.str(q.get("sport"));
        Integer levelNo = Params.intVal(q.get("levelNo"), null);
        Integer status = Params.intVal(q.get("status"), null);
        String keyword = Params.str(q.get("keyword"));
        Page<Course> page = courseMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<Course>lambdaQuery()
                        .eq(sport != null, Course::getSport, sport)
                        .eq(levelNo != null, Course::getLevelNo, levelNo)
                        .eq(status != null, Course::getStatus, status)
                        .and(keyword != null, w -> w.like(Course::getName, keyword).or().like(Course::getCourseNo, keyword))
                        .orderByDesc(Course::getCreateTime));
        Map<Long, String> users = refs.userNames();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Course c : page.getRecords()) {
            rows.add(courseRow(c, users));
        }
        return PageResult.of(rows, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<Map<String, Object>> courseOptions() {
        Map<Long, String> users = refs.userNames();
        return courseMapper.selectList(Wrappers.<Course>lambdaQuery().orderByDesc(Course::getCreateTime))
                .stream().map(c -> courseRow(c, users)).collect(Collectors.toList());
    }

    public List<Map<String, Object>> parentCourseList(String sport, Integer levelNo) {
        Map<Long, String> users = refs.userNames();
        return courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                        .eq(sport != null, Course::getSport, sport)
                        .eq(levelNo != null, Course::getLevelNo, levelNo)
                        .in(Course::getStatus, COURSE_OPEN, COURSE_FULL)
                        .orderByAsc(Course::getFee))
                .stream().map(c -> courseRow(c, users)).collect(Collectors.toList());
    }

    @Transactional
    public Course saveCourse(Map<String, Object> body) {
        Course c = new Course();
        c.setId(Params.num(body.get("id")));
        c.setName(Params.str(body.get("name")));
        c.setSport(Params.str(body.get("sport")));
        c.setLevelNo(Params.intVal(body.get("levelNo"), 1));
        c.setCoachId(Params.num(body.get("coachId")));
        c.setVenue(Params.str(body.get("venue")));
        c.setWeeks(Params.intVal(body.get("weeks"), 12));
        c.setHoursPerWeek(Params.intVal(body.get("hoursPerWeek"), 2));
        c.setFee(Params.decimal(body.get("fee"), "0"));
        c.setCapacity(Params.intVal(body.get("capacity"), 20));
        c.setCover(Params.str(body.get("cover")));
        c.setIntro(Params.str(body.get("intro")));
        c.setStatus(Params.intVal(body.get("status"), COURSE_OPEN));
        if (c.getName() == null || c.getSport() == null) {
            throw new BizException(400, "课程名称与项目不能为空");
        }
        if (c.getId() == null) {
            c.setCourseNo(NoGen.course());
            c.setEnrolled(0);
            courseMapper.insert(c);
        } else {
            courseMapper.updateById(c);
        }
        return c;
    }

    public void removeCourse(Long id) {
        long used = enrollMapper.selectCount(Wrappers.<CourseEnroll>lambdaQuery().eq(CourseEnroll::getCourseId, id));
        if (used > 0) {
            throw new BizException(400, "该课程已有 " + used + " 条报名记录，不能删除，请改为结课");
        }
        courseMapper.deleteById(id);
    }

    private Map<String, Object> courseRow(Course c, Map<Long, String> users) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("courseNo", c.getCourseNo());
        m.put("name", c.getName());
        m.put("sport", c.getSport());
        m.put("levelNo", c.getLevelNo());
        m.put("levelName", Refs.levelName(c.getLevelNo()));
        m.put("coachId", c.getCoachId());
        m.put("coachName", users.getOrDefault(c.getCoachId(), "—"));
        m.put("venue", c.getVenue());
        m.put("weeks", c.getWeeks());
        m.put("hoursPerWeek", c.getHoursPerWeek());
        m.put("fee", c.getFee());
        m.put("capacity", c.getCapacity());
        m.put("enrolled", c.getEnrolled());
        m.put("cover", c.getCover());
        m.put("intro", c.getIntro());
        m.put("status", c.getStatus());
        m.put("createTime", c.getCreateTime());
        return m;
    }

    /* ==================== 级别标准 ==================== */

    public PageResult<SportLevel> levelPage(Map<String, Object> q) {
        String sport = Params.str(q.get("sport"));
        Page<SportLevel> page = levelMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<SportLevel>lambdaQuery()
                        .eq(sport != null, SportLevel::getSport, sport)
                        .orderByAsc(SportLevel::getSport).orderByAsc(SportLevel::getLevelNo));
        return PageResult.of(page);
    }

    public List<SportLevel> levelOptions() {
        return levelMapper.selectList(Wrappers.<SportLevel>lambdaQuery()
                .orderByAsc(SportLevel::getSport).orderByAsc(SportLevel::getLevelNo));
    }

    @Transactional
    public SportLevel saveLevel(Map<String, Object> body) {
        SportLevel l = new SportLevel();
        l.setId(Params.num(body.get("id")));
        l.setSport(Params.str(body.get("sport")));
        l.setLevelNo(Params.intVal(body.get("levelNo"), 1));
        l.setName(Params.str(body.get("name")));
        l.setRequirements(Params.str(body.get("requirements")));
        l.setMinHours(Params.intVal(body.get("minHours"), 0));
        l.setFee(Params.decimal(body.get("fee"), "0"));
        if (l.getSport() == null || l.getName() == null) {
            throw new BizException(400, "项目与级别名不能为空");
        }
        if (l.getId() == null) {
            levelMapper.insert(l);
        } else {
            levelMapper.updateById(l);
        }
        return l;
    }

    public void removeLevel(Long id) {
        levelMapper.deleteById(id);
    }

    /* ==================== 学员档案 ==================== */

    public PageResult<Map<String, Object>> studentPage(Map<String, Object> q) {
        String sport = Params.str(q.get("sport"));
        Integer levelNo = Params.intVal(q.get("levelNo"), null);
        Long coachId = Params.num(q.get("coachId"));
        String keyword = Params.str(q.get("keyword"));
        Page<Student> page = studentMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<Student>lambdaQuery()
                        .eq(sport != null, Student::getSport, sport)
                        .eq(levelNo != null, Student::getCurrentLevel, levelNo)
                        .eq(coachId != null, Student::getCoachId, coachId)
                        .and(keyword != null, w -> w.like(Student::getName, keyword).or().like(Student::getStudentNo, keyword))
                        .orderByDesc(Student::getCreateTime));
        Map<Long, String> users = refs.userNames();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Student s : page.getRecords()) {
            rows.add(studentRow(s, users));
        }
        return PageResult.of(rows, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public Map<String, Object> studentDetail(Long id) {
        Student s = studentMapper.selectById(id);
        if (s == null) {
            throw new BizException(404, "学员不存在");
        }
        Map<Long, String> users = refs.userNames();
        Map<String, Object> data = new LinkedHashMap<>(studentRow(s, users));
        List<CourseLog> logs = logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getStudentId, id).orderByDesc(CourseLog::getClassDate).last("limit 30"));
        Map<Long, Course> courses = refs.courses();
        List<Map<String, Object>> logRows = new ArrayList<>();
        for (CourseLog l : logs) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("classDate", l.getClassDate());
            m.put("courseName", courses.containsKey(l.getCourseId()) ? courses.get(l.getCourseId()).getName() : "—");
            m.put("hours", l.getHours());
            m.put("skills", l.getSkills());
            m.put("comment", l.getComment());
            m.put("coachName", users.getOrDefault(l.getCoachId(), "—"));
            logRows.add(m);
        }
        data.put("logs", logRows);
        data.put("photos", photoMapper.selectList(Wrappers.<StudentPhoto>lambdaQuery()
                .eq(StudentPhoto::getStudentId, id).orderByDesc(StudentPhoto::getShootDate)));
        data.put("certs", resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getStudentId, id).eq(ExamResult::getPassed, 1)
                .isNotNull(ExamResult::getCertNo).orderByDesc(ExamResult::getScoreTime)));
        return data;
    }

    @Transactional
    public Student saveStudent(Map<String, Object> body) {
        Student s = new Student();
        s.setId(Params.num(body.get("id")));
        s.setName(Params.str(body.get("name")));
        s.setGender(Params.str(body.get("gender")));
        s.setBirthDate(Params.date(body.get("birthDate")));
        s.setSport(Params.str(body.get("sport")));
        s.setParentId(Params.num(body.get("parentId")));
        s.setCoachId(Params.num(body.get("coachId")));
        s.setCourseId(Params.num(body.get("courseId")));
        s.setCurrentLevel(Params.intVal(body.get("currentLevel"), 0));
        s.setAvatar(Params.str(body.get("avatar")));
        s.setStatus(Params.intVal(body.get("status"), 1));
        if (s.getName() == null || s.getSport() == null) {
            throw new BizException(400, "学员姓名与项目不能为空");
        }
        if (s.getId() == null) {
            s.setStudentNo(NoGen.student());
            s.setTotalHours(0);
            if (s.getAvatar() == null) {
                s.setAvatar("/uploads/seed/growth/03.jpg");
            }
            studentMapper.insert(s);
        } else {
            studentMapper.updateById(s);
        }
        return s;
    }

    private Map<String, Object> studentRow(Student s, Map<Long, String> users) {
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
        m.put("coachId", s.getCoachId());
        m.put("coachName", users.getOrDefault(s.getCoachId(), "—"));
        m.put("parentId", s.getParentId());
        m.put("parentName", users.getOrDefault(s.getParentId(), "—"));
        m.put("courseId", s.getCourseId());
        m.put("avatar", s.getAvatar());
        m.put("status", s.getStatus());
        m.put("createTime", s.getCreateTime());
        return m;
    }

    /** 机构端可选家长账号（建档时绑定） */
    public List<Map<String, Object>> parentOptions() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysUser u : userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getRoleCode, "PARENT").orderByAsc(SysUser::getId))) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getRealName());
            m.put("phone", u.getPhone());
            list.add(m);
        }
        return list;
    }

    public List<Map<String, Object>> coachOptions() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysUser u : userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getRoleCode, "COACH").orderByAsc(SysUser::getId))) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getRealName());
            m.put("avatar", u.getAvatar());
            m.put("phone", u.getPhone());
            list.add(m);
        }
        return list;
    }

    /* ==================== 课程报名 ==================== */

    public PageResult<Map<String, Object>> enrollPage(Map<String, Object> q) {
        Integer status = Params.intVal(q.get("status"), null);
        String keyword = Params.str(q.get("keyword"));
        Map<Long, Student> students = refs.students();
        Map<Long, Course> courses = refs.courses();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CourseEnroll e : enrollMapper.selectList(Wrappers.<CourseEnroll>lambdaQuery()
                .eq(status != null, CourseEnroll::getStatus, status)
                .orderByDesc(CourseEnroll::getCreateTime))) {
            Student s = students.get(e.getStudentId());
            Course c = courses.get(e.getCourseId());
            if (keyword != null && (s == null || !s.getName().contains(keyword)) && !e.getEnrollNo().contains(keyword)) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("enrollNo", e.getEnrollNo());
            m.put("studentId", e.getStudentId());
            m.put("studentName", s == null ? "—" : s.getName());
            m.put("courseId", e.getCourseId());
            m.put("courseName", c == null ? "—" : c.getName());
            m.put("fee", e.getFee());
            m.put("status", e.getStatus());
            m.put("remark", e.getRemark());
            m.put("auditTime", e.getAuditTime());
            m.put("createTime", e.getCreateTime());
            rows.add(m);
        }
        return slice(rows, q);
    }

    /** 审核课程报名：通过则把学员的课程改成该课程、学费入账（演示环境只改状态） */
    @Transactional
    public void auditEnroll(Long id, boolean pass, String remark) {
        CourseEnroll e = enrollMapper.selectById(id);
        if (e == null) {
            throw new BizException(404, "报名记录不存在");
        }
        if (e.getStatus() != null && e.getStatus() != ENROLL_WAIT) {
            throw new BizException(400, "该报名已审核，不能重复操作");
        }
        CourseEnroll patch = new CourseEnroll();
        patch.setId(id);
        patch.setStatus(pass ? ENROLL_PASS : ENROLL_REJECT);
        patch.setRemark(remark);
        patch.setAuditTime(LocalDateTime.now());
        enrollMapper.updateById(patch);
        if (pass) {
            Student s = new Student();
            s.setId(e.getStudentId());
            s.setCourseId(e.getCourseId());
            studentMapper.updateById(s);
            Course c = courseMapper.selectById(e.getCourseId());
            if (c != null) {
                Course cp = new Course();
                cp.setId(c.getId());
                cp.setEnrolled((c.getEnrolled() == null ? 0 : c.getEnrolled()) + 1);
                courseMapper.updateById(cp);
            }
        }
    }

    /* ==================== 上课记录 ==================== */

    public PageResult<Map<String, Object>> courseLogPage(Map<String, Object> q) {
        LocalDate date = Params.date(q.get("date"));
        Long coachId = Params.num(q.get("coachId"));
        String sport = Params.str(q.get("sport"));
        String keyword = Params.str(q.get("keyword"));
        Map<Long, Student> students = refs.students();
        Map<Long, Course> courses = refs.courses();
        Map<Long, String> users = refs.userNames();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CourseLog l : logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(date != null, CourseLog::getClassDate, date)
                .eq(coachId != null, CourseLog::getCoachId, coachId)
                .orderByDesc(CourseLog::getClassDate).orderByDesc(CourseLog::getId))) {
            Student s = students.get(l.getStudentId());
            Course c = courses.get(l.getCourseId());
            if (sport != null && (c == null || !sport.equals(c.getSport()))) {
                continue;
            }
            if (keyword != null && (s == null || !s.getName().contains(keyword))) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("classDate", l.getClassDate());
            m.put("startTime", l.getStartTime());
            m.put("studentId", l.getStudentId());
            m.put("studentName", s == null ? "—" : s.getName());
            m.put("courseName", c == null ? "—" : c.getName());
            m.put("sport", c == null ? "—" : c.getSport());
            m.put("hours", l.getHours());
            m.put("skills", l.getSkills());
            m.put("comment", l.getComment());
            m.put("coachId", l.getCoachId());
            m.put("coachName", users.getOrDefault(l.getCoachId(), "—"));
            rows.add(m);
        }
        return slice(rows, q);
    }

    /* ==================== 教练统计 ==================== */

    /** 教练列表：在训学员数、近 30 天课时、考级通过率 */
    public List<Map<String, Object>> coachStats() {
        LocalDate from = LocalDate.now().minusDays(30);
        Map<Long, Long> studentCount = new LinkedHashMap<>();
        for (Student s : studentMapper.selectList(Wrappers.<Student>lambdaQuery())) {
            studentCount.merge(s.getCoachId(), 1L, Long::sum);
        }
        Map<Long, BigDecimal> monthHours = new LinkedHashMap<>();
        for (CourseLog l : logMapper.selectList(Wrappers.<CourseLog>lambdaQuery().ge(CourseLog::getClassDate, from))) {
            monthHours.merge(l.getCoachId(), l.getHours() == null ? BigDecimal.ZERO : l.getHours(), BigDecimal::add);
        }
        // 通过率：该教练名下学员的所有考级成绩
        Map<Long, long[]> rate = new LinkedHashMap<>();
        Map<Long, Student> students = refs.students();
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery())) {
            Student s = students.get(r.getStudentId());
            if (s == null) {
                continue;
            }
            long[] arr = rate.computeIfAbsent(s.getCoachId(), k -> new long[2]);
            arr[0] += 1;
            if (r.getPassed() != null && r.getPassed() == 1) {
                arr[1] += 1;
            }
        }
        Map<Long, String> users = refs.userNames();
        Map<Long, String> avatars = refs.avatars();
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysUser u : userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getRoleCode, "COACH").orderByAsc(SysUser::getId))) {
            long[] arr = rate.getOrDefault(u.getId(), new long[2]);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getRealName());
            m.put("username", u.getUsername());
            m.put("phone", u.getPhone());
            m.put("avatar", avatars.get(u.getId()));
            m.put("sport", coachSport(u.getId()));
            m.put("venue", coachVenue(u.getId()));
            m.put("studentCount", studentCount.getOrDefault(u.getId(), 0L));
            m.put("monthHours", monthHours.getOrDefault(u.getId(), BigDecimal.ZERO));
            m.put("passRate", arr[0] == 0 ? 0 : Math.round(arr[1] * 1000.0 / arr[0]) / 10.0);
            m.put("lastLoginAt", u.getLastLoginAt());
            m.put("status", u.getStatus());
            list.add(m);
        }
        list.sort((a, b) -> Long.compare((Long) b.get("studentCount"), (Long) a.get("studentCount")));
        return list;
    }

    private String coachSport(Long coachId) {
        List<Course> cs = courseMapper.selectList(Wrappers.<Course>lambdaQuery().eq(Course::getCoachId, coachId));
        return cs.isEmpty() ? "—" : cs.get(0).getSport();
    }

    private String coachVenue(Long coachId) {
        List<Course> cs = courseMapper.selectList(Wrappers.<Course>lambdaQuery().eq(Course::getCoachId, coachId));
        return cs.isEmpty() ? "—" : cs.get(0).getVenue();
    }

    /* ==================== 公告 ==================== */

    public PageResult<SysNotice> noticePage(Map<String, Object> q) {
        Integer status = Params.intVal(q.get("status"), null);
        Page<SysNotice> page = noticeMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<SysNotice>lambdaQuery()
                        .eq(status != null, SysNotice::getPublishStatus, status)
                        .orderByDesc(SysNotice::getCreateTime));
        return PageResult.of(page);
    }

    @Transactional
    public SysNotice saveNotice(Map<String, Object> body) {
        SysNotice n = new SysNotice();
        n.setId(Params.num(body.get("id")));
        n.setTitle(Params.str(body.get("title")));
        n.setContent(Params.str(body.get("content")));
        n.setTargetRole(Params.str(body.get("targetRole")));
        Integer status = Params.intVal(body.get("publishStatus"), 0);
        n.setPublishStatus(status);
        if (status == 1) {
            n.setPublishAt(LocalDateTime.now());
        }
        if (n.getTitle() == null) {
            throw new BizException(400, "公告标题不能为空");
        }
        if (n.getId() == null) {
            n.setCreateBy(com.yuntu.sport.common.LoginUser.id());
            noticeMapper.insert(n);
        } else {
            noticeMapper.updateById(n);
        }
        return n;
    }

    public void removeNotice(Long id) {
        noticeMapper.deleteById(id);
    }

    /** 公开公告列表（登录页 / 门户不登录也能看已发布公告） */
    public PageResult<SysNotice> publicNoticePage(Map<String, Object> q) {
        Page<SysNotice> page = noticeMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<SysNotice>lambdaQuery()
                        .eq(SysNotice::getPublishStatus, 1)
                        .orderByDesc(SysNotice::getPublishAt));
        return PageResult.of(page);
    }

    /* ==================== 工具 ==================== */

    private <T> PageResult<T> slice(List<T> rows, Map<String, Object> q) {
        long page = page(q);
        long size = size(q);
        int from = (int) Math.min((page - 1) * size, rows.size());
        int to = (int) Math.min(from + size, rows.size());
        return PageResult.of(new ArrayList<>(rows.subList(from, to)), rows.size(), page, size);
    }

    private long page(Map<String, Object> q) {
        return Math.max(1, Long.parseLong(String.valueOf(q.getOrDefault("page", "1"))));
    }

    private long size(Map<String, Object> q) {
        long s = Long.parseLong(String.valueOf(q.getOrDefault("size", "10")));
        return Math.min(Math.max(s, 1), 100);
    }
}
