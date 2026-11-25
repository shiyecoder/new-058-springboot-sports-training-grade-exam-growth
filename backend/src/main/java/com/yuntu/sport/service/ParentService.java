package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.LoginUser;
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
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 家长门户：我的孩子、成长档案、选课报名、考级报名与缴费、成绩证书、公告。
 *
 * 数据归属校验：所有接口都以 parent_id = 当前登录人 为准，找不到孩子一律 403，
 * 防止改 URL 里的 studentId 看别人家孩子（需求 6「接口防越权」）。
 */
@Service
public class ParentService {

    @Resource
    private StudentMapper studentMapper;
    @Resource
    private CourseMapper courseMapper;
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
    private SportLevelMapper levelMapper;
    @Resource
    private SysNoticeMapper noticeMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private Refs refs;
    @Resource
    private OrgService orgService;
    @Resource
    private ExamService examService;

    /* ==================== 首页 ==================== */

    public Map<String, Object> home() {
        List<Student> children = myChildren();
        Map<String, Object> data = new LinkedHashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Student s : children) {
            Map<String, Object> card = card(s);
            List<CourseLog> recent = logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                    .eq(CourseLog::getStudentId, s.getId())
                    .orderByDesc(CourseLog::getClassDate).last("limit 1"));
            card.put("lastLog", recent.isEmpty() ? null : recent.get(0));
            long certs = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                    .eq(ExamResult::getStudentId, s.getId())
                    .eq(ExamResult::getPassed, 1).isNotNull(ExamResult::getCertNo));
            card.put("certCount", certs);
            long unpaid = applyMapper.selectCount(Wrappers.<ExamApply>lambdaQuery()
                    .eq(ExamApply::getStudentId, s.getId()).eq(ExamApply::getPayStatus, 0));
            card.put("unpaid", unpaid);
            list.add(card);
        }
        long unpaidTotal = applyMapper.selectCount(Wrappers.<ExamApply>lambdaQuery()
                .in(!children.isEmpty(), ExamApply::getStudentId, ids(children))
                .eq(ExamApply::getPayStatus, 0));
        data.put("children", list);
        data.put("unpaidTotal", unpaidTotal);
        data.put("recommend", orgService.parentCourseList(null, null).stream().limit(3).toList());
        data.put("notices", noticeMapper.selectList(Wrappers.<SysNotice>lambdaQuery()
                .eq(SysNotice::getPublishStatus, 1)
                .and(w -> w.isNull(SysNotice::getTargetRole).or().in(SysNotice::getTargetRole, "PARENT", "ALL"))
                .orderByDesc(SysNotice::getPublishAt).last("limit 3")));
        return data;
    }

    /* ==================== 我的孩子 ==================== */

    public List<Student> myChildren() {
        return studentMapper.selectList(Wrappers.<Student>lambdaQuery()
                .eq(Student::getParentId, LoginUser.id()).orderByAsc(Student::getId));
    }

    private List<Long> ids(List<Student> list) {
        return list.stream().map(Student::getId).toList();
    }

    /** 学员建档（家长端）：项目必填，教练按该项目的课程自动带出 */
    @Transactional
    public Student addChild(Map<String, Object> body) {
        Student s = new Student();
        s.setName(Params.str(body.get("name")));
        s.setGender(Params.str(body.get("gender")));
        s.setBirthDate(Params.date(body.get("birthDate")));
        s.setSport(Params.str(body.get("sport")));
        if (s.getName() == null || s.getSport() == null || s.getBirthDate() == null) {
            throw new BizException(400, "姓名、出生日期、项目不能为空");
        }
        Course c = courseMapper.selectOne(Wrappers.<Course>lambdaQuery()
                .eq(Course::getSport, s.getSport()).in(Course::getStatus, 1, 2)
                .orderByAsc(Course::getFee).last("limit 1"));
        s.setStudentNo(NoGen.student());
        s.setParentId(LoginUser.id());
        s.setCoachId(c == null ? null : c.getCoachId());
        s.setCourseId(c == null ? null : c.getId());
        s.setCurrentLevel(0);
        s.setTotalHours(0);
        s.setAvatar("/uploads/seed/growth/0" + (1 + (int) (Math.random() * 6)) + ".jpg");
        s.setStatus(1);
        studentMapper.insert(s);
        return s;
    }

    /* ==================== 成长档案 ==================== */

    public Map<String, Object> growth(Long studentId) {
        Student s = owned(studentId);
        List<CourseLog> logs = logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getStudentId, studentId)
                .orderByAsc(CourseLog::getClassDate));
        Map<Long, String> users = refs.userNames();
        Map<Long, Course> courses = refs.courses();

        // 课时累积曲线（近 6 个月，累计值）
        YearMonth thisMonth = YearMonth.from(LocalDate.now());
        List<String> months = new ArrayList<>();
        List<Integer> series = new ArrayList<>();
        int base = logs.stream()
                .filter(l -> l.getClassDate() != null && l.getClassDate().isBefore(thisMonth.atDay(1)))
                .map(l -> l.getHours() == null ? 0 : l.getHours().intValue()).mapToInt(Integer::intValue).sum();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = thisMonth.minusMonths(i);
            months.add(ym.getMonthValue() + "月");
            base += logs.stream()
                    .filter(l -> l.getClassDate() != null && YearMonth.from(l.getClassDate()).equals(ym))
                    .map(l -> l.getHours() == null ? 0 : l.getHours().intValue()).mapToInt(Integer::intValue).sum();
            series.add(base);
        }

        // 技能雷达：按近期评语/技能点里出现的关键词计分（无数据时给基础分，不编造分数来源）
        Map<String, String[]> dims = new LinkedHashMap<>();
        dims.put("体能", new String[]{"跑", "折返", "核心", "力量", "体能"});
        dims.put("技术", new String[]{"投篮", "运球", "传球", "划手", "打腿", "踢", "品势", "上篮"});
        dims.put("协调", new String[]{"步法", "转身", "换气", "节奏", "协调"});
        dims.put("专注", new String[]{"注意", "专注", "纪律", "稳定"});
        dims.put("对抗", new String[]{"对抗", "实战", "三对三", "防守"});
        dims.put("礼仪", new String[]{"礼仪", "口令", "礼"});
        int level = s.getCurrentLevel() == null ? 0 : s.getCurrentLevel();
        Map<String, Integer> radar = new LinkedHashMap<>();
        dims.forEach((dim, words) -> {
            long hits = logs.stream().filter(l -> {
                String text = (l.getSkills() == null ? "" : l.getSkills()) + (l.getComment() == null ? "" : l.getComment());
                for (String w : words) {
                    if (text.contains(w)) {
                        return true;
                    }
                }
                return false;
            }).count();
            radar.put(dim, Math.min(100, 40 + level * 8 + (int) Math.min(32, hits * 3)));
        });

        // 下一级别还差多少课时
        SportLevel next = levelMapper.selectOne(Wrappers.<SportLevel>lambdaQuery()
                .eq(SportLevel::getSport, s.getSport()).eq(SportLevel::getLevelNo, level + 1).last("limit 1"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("student", card(s));
        data.put("months", months);
        data.put("hourSeries", series);
        data.put("radar", radar);
        data.put("nextLevel", next);
        data.put("nextNeed", next == null ? 0 : Math.max(0, next.getMinHours() - (s.getTotalHours() == null ? 0 : s.getTotalHours())));
        data.put("certs", certList(studentId));
        data.put("photos", photoMapper.selectList(Wrappers.<StudentPhoto>lambdaQuery()
                .eq(StudentPhoto::getStudentId, studentId).orderByDesc(StudentPhoto::getShootDate)));
        data.put("logs", logs.stream().sorted((a, b) -> b.getClassDate().compareTo(a.getClassDate())).limit(20)
                .map(l -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", l.getId());
                    m.put("classDate", l.getClassDate());
                    m.put("courseName", courses.containsKey(l.getCourseId()) ? courses.get(l.getCourseId()).getName() : "—");
                    m.put("hours", l.getHours());
                    m.put("skills", l.getSkills());
                    m.put("comment", l.getComment());
                    m.put("coachName", users.getOrDefault(l.getCoachId(), "—"));
                    return m;
                }).toList());
        return data;
    }

    /** 课时记录（家长端分页） */
    public PageResult<Map<String, Object>> logPage(Map<String, Object> q, Long studentId) {
        Student s = studentId == null ? firstChild() : owned(studentId);
        Map<Long, String> users = refs.userNames();
        Map<Long, Course> courses = refs.courses();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CourseLog l : logMapper.selectList(Wrappers.<CourseLog>lambdaQuery()
                .eq(CourseLog::getStudentId, s.getId())
                .orderByDesc(CourseLog::getClassDate).orderByDesc(CourseLog::getId))) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("classDate", l.getClassDate());
            m.put("startTime", l.getStartTime());
            m.put("courseName", courses.containsKey(l.getCourseId()) ? courses.get(l.getCourseId()).getName() : "—");
            m.put("hours", l.getHours());
            m.put("skills", l.getSkills());
            m.put("comment", l.getComment());
            m.put("coachName", users.getOrDefault(l.getCoachId(), "—"));
            rows.add(m);
        }
        long page = Math.max(1, Long.parseLong(String.valueOf(q.getOrDefault("page", "1"))));
        long size = Math.min(Math.max(Long.parseLong(String.valueOf(q.getOrDefault("size", "10"))), 1), 100);
        int from = (int) Math.min((page - 1) * size, rows.size());
        int to = (int) Math.min(from + size, rows.size());
        return PageResult.of(new ArrayList<>(rows.subList(from, to)), rows.size(), page, size);
    }

    /* ==================== 选课报名 ==================== */

    public List<Map<String, Object>> courses(String sport, Integer levelNo) {
        return orgService.parentCourseList(sport, levelNo);
    }

    @Transactional
    public Map<String, Object> enroll(Long courseId, Long studentId) {
        Student s = owned(studentId);
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException(404, "课程不存在");
        }
        if (c.getStatus() != null && c.getStatus() == 2) {
            throw new BizException(400, "该课程已满班");
        }
        long dup = enrollMapper.selectCount(Wrappers.<CourseEnroll>lambdaQuery()
                .eq(CourseEnroll::getStudentId, studentId)
                .eq(CourseEnroll::getCourseId, courseId)
                .in(CourseEnroll::getStatus, 0, 1));
        if (dup > 0) {
            throw new BizException(400, "已提交过该课程的报名");
        }
        CourseEnroll e = new CourseEnroll();
        e.setEnrollNo(NoGen.enroll());
        e.setStudentId(s.getId());
        e.setCourseId(courseId);
        e.setFee(c.getFee());
        e.setStatus(0);
        enrollMapper.insert(e);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("enrollNo", e.getEnrollNo());
        data.put("id", e.getId());
        return data;
    }

    public List<Map<String, Object>> myEnrolls() {
        Map<Long, Course> courses = refs.courses();
        Map<Long, Student> students = refs.students();
        List<Map<String, Object>> list = new ArrayList<>();
        for (CourseEnroll e : enrollMapper.selectList(Wrappers.<CourseEnroll>lambdaQuery()
                .in(!myChildren().isEmpty(), CourseEnroll::getStudentId, ids(myChildren()))
                .orderByDesc(CourseEnroll::getCreateTime))) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("enrollNo", e.getEnrollNo());
            m.put("studentName", students.containsKey(e.getStudentId()) ? students.get(e.getStudentId()).getName() : "—");
            Course c = courses.get(e.getCourseId());
            m.put("courseName", c == null ? "—" : c.getName());
            m.put("fee", e.getFee());
            m.put("status", e.getStatus());
            m.put("remark", e.getRemark());
            m.put("createTime", e.getCreateTime());
            list.add(m);
        }
        return list;
    }

    /* ==================== 考级报名 ==================== */

    public Map<String, Object> examPage(Long studentId) {
        Student s = studentId == null ? firstChild() : owned(studentId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("student", card(s));
        data.put("exams", examService.examsForStudent(s.getId()));
        data.put("applies", applyList(s.getId()));
        data.put("levels", levelMapper.selectList(Wrappers.<SportLevel>lambdaQuery()
                .eq(SportLevel::getSport, s.getSport()).orderByAsc(SportLevel::getLevelNo)));
        return data;
    }

    @Transactional
    public Map<String, Object> apply(Long examId, Long studentId) {
        owned(studentId);
        return examService.apply(examId, studentId);
    }

    public void pay(Long applyId) {
        examService.pay(applyId);
    }

    public List<Map<String, Object>> applyList(Long studentId) {
        Map<Long, Exam> exams = refs.exams();
        List<Map<String, Object>> list = new ArrayList<>();
        for (ExamApply a : applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery()
                .eq(studentId != null, ExamApply::getStudentId, studentId)
                .in(studentId == null && !myChildren().isEmpty(), ExamApply::getStudentId, ids(myChildren()))
                .orderByDesc(ExamApply::getCreateTime))) {
            Exam e = exams.get(a.getExamId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("applyNo", a.getApplyNo());
            m.put("examId", a.getExamId());
            m.put("examText", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()) + " · " + e.getExamDate());
            m.put("examDate", e == null ? null : e.getExamDate());
            m.put("venue", e == null ? "—" : e.getVenue());
            m.put("fee", a.getFee());
            m.put("payStatus", a.getPayStatus());
            m.put("payTime", a.getPayTime());
            m.put("resultStatus", a.getResultStatus());
            m.put("createTime", a.getCreateTime());
            list.add(m);
        }
        return list;
    }

    /* ==================== 成绩证书 ==================== */

    public Map<String, Object> results(Long studentId) {
        Student s = studentId == null ? firstChild() : owned(studentId);
        Map<Long, Exam> exams = refs.exams();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getStudentId, s.getId())
                .orderByDesc(ExamResult::getScoreTime))) {
            Exam e = exams.get(r.getExamId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("examDate", e == null ? null : e.getExamDate());
            m.put("venue", e == null ? "—" : e.getVenue());
            m.put("levelText", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()));
            m.put("score", r.getScore());
            m.put("passed", r.getPassed());
            m.put("certNo", r.getCertNo());
            m.put("certUrl", r.getCertUrl());
            m.put("comment", r.getComment());
            m.put("scoreTime", r.getScoreTime());
            rows.add(m);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("student", card(s));
        data.put("results", rows);
        data.put("certs", certList(s.getId()));
        return data;
    }

    private List<Map<String, Object>> certList(Long studentId) {
        Map<Long, Exam> exams = refs.exams();
        List<Map<String, Object>> list = new ArrayList<>();
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getStudentId, studentId)
                .eq(ExamResult::getPassed, 1).isNotNull(ExamResult::getCertNo)
                .orderByDesc(ExamResult::getScoreTime))) {
            Exam e = exams.get(r.getExamId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("certNo", r.getCertNo());
            m.put("certUrl", r.getCertUrl());
            m.put("score", r.getScore());
            m.put("levelText", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()));
            m.put("issueDate", r.getScoreTime() == null ? null : r.getScoreTime().toLocalDate());
            list.add(m);
        }
        return list;
    }

    /* ==================== 公告 ==================== */

    public List<SysNotice> notices() {
        return noticeMapper.selectList(Wrappers.<SysNotice>lambdaQuery()
                .eq(SysNotice::getPublishStatus, 1)
                .and(w -> w.isNull(SysNotice::getTargetRole).or().in(SysNotice::getTargetRole, "PARENT", "ALL"))
                .orderByDesc(SysNotice::getPublishAt));
    }

    /* ==================== 工具 ==================== */

    private Student firstChild() {
        List<Student> list = myChildren();
        if (list.isEmpty()) {
            throw new BizException(404, "尚未绑定学员，请先添加孩子档案");
        }
        return list.get(0);
    }

    private Student owned(Long studentId) {
        Student s = studentMapper.selectById(studentId);
        if (s == null) {
            throw new BizException(404, "学员不存在");
        }
        if (!LoginUser.id().equals(s.getParentId())) {
            throw new BizException(403, "只能查看本人孩子的档案");
        }
        return s;
    }

    private Map<String, Object> card(Student s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("studentNo", s.getStudentNo());
        m.put("name", s.getName());
        m.put("gender", s.getGender());
        m.put("birthDate", s.getBirthDate());
        m.put("age", s.getBirthDate() == null ? null
                : ChronoUnit.YEARS.between(s.getBirthDate(), LocalDate.now()));
        m.put("sport", s.getSport());
        m.put("levelNo", s.getCurrentLevel());
        m.put("levelName", s.getCurrentLevel() == null || s.getCurrentLevel() == 0
                ? "未定级" : Refs.levelName(s.getCurrentLevel()));
        m.put("totalHours", s.getTotalHours());
        m.put("avatar", s.getAvatar());
        m.put("courseId", s.getCourseId());
        Course c = s.getCourseId() == null ? null : courseMapper.selectById(s.getCourseId());
        m.put("courseName", c == null ? "—" : c.getName());
        Map<Long, String> users = refs.userNames();
        m.put("coachName", users.getOrDefault(s.getCoachId(), "—"));
        // 下一级别最低课时，用于首页「还差多少」文案
        SportLevel next = levelMapper.selectOne(Wrappers.<SportLevel>lambdaQuery()
                .eq(SportLevel::getSport, s.getSport())
                .eq(SportLevel::getLevelNo, (s.getCurrentLevel() == null ? 0 : s.getCurrentLevel()) + 1)
                .last("limit 1"));
        m.put("nextMinHours", next == null ? null : next.getMinHours());
        return m;
    }

    /** 供控制层校验归属（成长档案、成绩、课时记录共用） */
    public void checkOwned(Long studentId) {
        owned(studentId);
    }

    @SuppressWarnings("unused")
    private BigDecimal zero() {
        return BigDecimal.ZERO;
    }

    @SuppressWarnings("unused")
    private SysUser current() {
        return userMapper.selectById(LoginUser.id());
    }
}
