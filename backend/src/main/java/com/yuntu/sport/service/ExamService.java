package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuntu.sport.common.BizException;
import com.yuntu.sport.common.LoginUser;
import com.yuntu.sport.common.NoGen;
import com.yuntu.sport.common.PageResult;
import com.yuntu.sport.common.Params;
import com.yuntu.sport.entity.Exam;
import com.yuntu.sport.entity.ExamApply;
import com.yuntu.sport.entity.ExamResult;
import com.yuntu.sport.entity.SportLevel;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.mapper.ExamApplyMapper;
import com.yuntu.sport.mapper.ExamMapper;
import com.yuntu.sport.mapper.ExamResultMapper;
import com.yuntu.sport.mapper.SportLevelMapper;
import com.yuntu.sport.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 考级全流程：排考场次 → 报名校验 → 缴费 → 成绩录入 → 生成证书 → 在线验真。
 *
 * 三条硬性业务规则（需求文档 3.4）：
 *   1. 课时未达该级别最低要求不可报名；
 *   2. 考级不通过需间隔 30 天方可重考；
 *   3. 证书编号唯一，可在线验真。
 *
 * 另外补充两条由文档流程推导出的约束（已写入 verify/01-gap.md）：
 *   - 逐级报考：只能报「当前级别 + 1」的场次，不能跳级；
 *   - 未缴费不可录入成绩，避免出现「没交钱却有证书」。
 */
@Service
public class ExamService {

    /** 场次状态：0 未开始 1 报名中 2 已结束 */
    public static final int EXAM_NOT_START = 0;
    public static final int EXAM_ENROLLING = 1;
    public static final int EXAM_FINISHED = 2;

    /** 缴费状态：0 待缴费 1 已缴费 */
    public static final int PAY_WAIT = 0;
    public static final int PAY_DONE = 1;

    /** 考试结果状态：0 待考试 1 通过 2 未通过 3 缺考 */
    public static final int RES_WAIT = 0;
    public static final int RES_PASS = 1;
    public static final int RES_FAIL = 2;

    private static final BigDecimal PASS_SCORE = new BigDecimal("60");

    @Value("${app.exam.retry-days:30}")
    private int retryDays;

    @Resource
    private ExamMapper examMapper;
    @Resource
    private ExamApplyMapper applyMapper;
    @Resource
    private ExamResultMapper resultMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private SportLevelMapper levelMapper;
    @Resource
    private Refs refs;
    @Resource
    private CertService certService;

    /* ==================== 场次 ==================== */

    public PageResult<Map<String, Object>> examPage(Map<String, Object> q) {
        String sport = Params.str(q.get("sport"));
        Integer status = Params.intVal(q.get("status"), null);
        LocalDate date = Params.date(q.get("date"));
        Page<Exam> page = examMapper.selectPage(new Page<>(page(q), size(q)),
                Wrappers.<Exam>lambdaQuery()
                        .eq(sport != null, Exam::getSport, sport)
                        .eq(status != null, Exam::getStatus, status)
                        .eq(date != null, Exam::getExamDate, date)
                        .orderByDesc(Exam::getExamDate).orderByAsc(Exam::getStartTime));
        Map<Long, String> users = refs.userNames();
        Map<Long, Long> appliedMap = appliedCount();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Exam e : page.getRecords()) {
            Map<String, Object> m = baseExam(e, users, appliedMap);
            rows.add(m);
        }
        return PageResult.of(rows, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public List<Map<String, Object>> examOptions() {
        Map<Long, String> users = refs.userNames();
        Map<Long, Long> appliedMap = appliedCount();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Exam e : examMapper.selectList(Wrappers.<Exam>lambdaQuery().orderByDesc(Exam::getExamDate))) {
            list.add(baseExam(e, users, appliedMap));
        }
        return list;
    }

    /** 新增 / 编辑场次（机构） */
    @Transactional
    public Exam saveExam(Map<String, Object> body) {
        Exam e = new Exam();
        e.setId(Params.num(body.get("id")));
        e.setSport(Params.str(body.get("sport")));
        e.setLevelNo(Params.intVal(body.get("levelNo"), null));
        e.setExamDate(Params.date(body.get("examDate")));
        e.setStartTime(Params.str(body.get("startTime")));
        e.setVenue(Params.str(body.get("venue")));
        e.setQuota(Params.intVal(body.get("quota"), 20));
        e.setExaminerId(Params.num(body.get("examinerId")));
        e.setStatus(Params.intVal(body.get("status"), EXAM_ENROLLING));
        if (e.getSport() == null || e.getLevelNo() == null || e.getExamDate() == null) {
            throw new BizException(400, "项目、级别、考试日期不能为空");
        }
        if (e.getId() == null) {
            e.setExamNo(NoGen.exam());
            e.setApplied(0);
            examMapper.insert(e);
        } else {
            examMapper.updateById(e);
        }
        return e;
    }

    /** 场次报名人数（含未缴费），用于「报名 / 名额」展示 */
    public Map<Long, Long> appliedCount() {
        Map<Long, Long> m = new LinkedHashMap<>();
        for (ExamApply a : applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery())) {
            m.merge(a.getExamId(), 1L, Long::sum);
        }
        return m;
    }

    /* ==================== 报名与缴费 ==================== */

    /**
     * 考级报名（家长端）：逐条校验后写 exam_apply，返回报名号。
     */
    @Transactional
    public Map<String, Object> apply(Long examId, Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BizException(404, "学员不存在");
        }
        if ("PARENT".equals(LoginUser.role()) && !LoginUser.id().equals(student.getParentId())) {
            throw new BizException(403, "只能为本人孩子报名");
        }
        Exam exam = examMapper.selectById(examId);
        if (exam == null) {
            throw new BizException(404, "考级场次不存在");
        }
        if (exam.getStatus() == null || exam.getStatus() != EXAM_ENROLLING) {
            throw new BizException(400, "该场次当前不在报名中");
        }
        if (exam.getExamDate().isBefore(LocalDate.now())) {
            throw new BizException(400, "该场次已过考试日期");
        }
        long applied = applyMapper.selectCount(Wrappers.<ExamApply>lambdaQuery().eq(ExamApply::getExamId, examId));
        if (exam.getQuota() != null && applied >= exam.getQuota()) {
            throw new BizException(400, "该场次名额已满");
        }
        if (!exam.getSport().equals(student.getSport())) {
            throw new BizException(400, "学员项目与场次项目不一致");
        }
        int current = student.getCurrentLevel() == null ? 0 : student.getCurrentLevel();
        if (exam.getLevelNo() <= current) {
            throw new BizException(400, "已取得该级别证书，无需重复报名");
        }
        if (exam.getLevelNo() > current + 1) {
            throw new BizException(400, "需先通过" + Refs.levelName(current + 1) + "考级，不能跳级报考");
        }

        SportLevel level = levelMapper.selectOne(Wrappers.<SportLevel>lambdaQuery()
                .eq(SportLevel::getSport, exam.getSport())
                .eq(SportLevel::getLevelNo, exam.getLevelNo()).last("limit 1"));
        if (level == null) {
            throw new BizException(400, "该级别标准未配置");
        }
        int hours = student.getTotalHours() == null ? 0 : student.getTotalHours();
        if (hours < level.getMinHours()) {
            throw new BizException(400, "累计课时 " + hours + " 未达该级别最低要求 " + level.getMinHours() + " 课时");
        }

        // 规则 2：不通过需间隔 N 天
        ExamResult lastFail = resultMapper.selectOne(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getStudentId, studentId)
                .eq(ExamResult::getPassed, 0)
                .orderByDesc(ExamResult::getScoreTime).last("limit 1"));
        if (lastFail != null && lastFail.getScoreTime() != null) {
            long days = ChronoUnit.DAYS.between(lastFail.getScoreTime().toLocalDate(), LocalDate.now());
            if (days < retryDays) {
                throw new BizException(400, "上次考核未通过，需间隔 " + retryDays + " 天（还剩 " + (retryDays - days) + " 天）");
            }
        }

        long dup = applyMapper.selectCount(Wrappers.<ExamApply>lambdaQuery()
                .eq(ExamApply::getExamId, examId).eq(ExamApply::getStudentId, studentId));
        if (dup > 0) {
            throw new BizException(400, "该学员已报名此场次");
        }

        ExamApply apply = new ExamApply();
        apply.setApplyNo(NoGen.apply());
        apply.setExamId(examId);
        apply.setStudentId(studentId);
        apply.setFee(level.getFee());
        apply.setPayStatus(PAY_WAIT);
        apply.setResultStatus(RES_WAIT);
        applyMapper.insert(apply);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("applyNo", apply.getApplyNo());
        data.put("applyId", apply.getId());
        data.put("fee", level.getFee());
        return data;
    }

    /** 家长缴费（演示环境为直接置为已缴费，真实项目对接支付回调） */
    @Transactional
    public void pay(Long applyId) {
        ExamApply apply = applyMapper.selectById(applyId);
        if (apply == null) {
            throw new BizException(404, "报名记录不存在");
        }
        Student student = studentMapper.selectById(apply.getStudentId());
        if ("PARENT".equals(LoginUser.role())
                && (student == null || !LoginUser.id().equals(student.getParentId()))) {
            throw new BizException(403, "只能为本人孩子缴费");
        }
        if (apply.getPayStatus() != null && apply.getPayStatus() == PAY_DONE) {
            throw new BizException(400, "该报名已缴费");
        }
        ExamApply patch = new ExamApply();
        patch.setId(applyId);
        patch.setPayStatus(PAY_DONE);
        patch.setPayTime(LocalDateTime.now());
        applyMapper.updateById(patch);
    }

    public PageResult<Map<String, Object>> applyPage(Map<String, Object> q) {
        Long examId = Params.num(q.get("examId"));
        Integer payStatus = Params.intVal(q.get("payStatus"), null);
        String keyword = Params.str(q.get("keyword"));
        Map<Long, Student> students = refs.students();
        Map<Long, Exam> exams = refs.exams();
        List<ExamApply> all = applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery()
                .eq(examId != null, ExamApply::getExamId, examId)
                .eq(payStatus != null, ExamApply::getPayStatus, payStatus)
                .orderByDesc(ExamApply::getCreateTime));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ExamApply a : all) {
            Student s = students.get(a.getStudentId());
            Exam e = exams.get(a.getExamId());
            if (keyword != null) {
                boolean hit = a.getApplyNo().contains(keyword)
                        || (s != null && (s.getName().contains(keyword) || s.getStudentNo().contains(keyword)));
                if (!hit) {
                    continue;
                }
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("applyNo", a.getApplyNo());
            m.put("studentId", a.getStudentId());
            m.put("studentName", s == null ? "—" : s.getName());
            m.put("studentNo", s == null ? "" : s.getStudentNo());
            m.put("examId", a.getExamId());
            m.put("examText", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()) + " · " + e.getExamDate());
            m.put("fee", a.getFee());
            m.put("payStatus", a.getPayStatus());
            m.put("payTime", a.getPayTime());
            m.put("resultStatus", a.getResultStatus());
            m.put("createTime", a.getCreateTime());
            rows.add(m);
        }
        return slice(rows, q);
    }

    /** 家长端可报名场次：带达标结论与不可报原因 */
    public List<Map<String, Object>> examsForStudent(Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BizException(404, "学员不存在");
        }
        Map<String, SportLevel> levels = refs.levels();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Exam e : examMapper.selectList(Wrappers.<Exam>lambdaQuery()
                .eq(Exam::getSport, student.getSport())
                .ge(Exam::getExamDate, LocalDate.now().minusDays(1))
                .in(Exam::getStatus, EXAM_ENROLLING)
                .orderByAsc(Exam::getExamDate))) {
            SportLevel lv = levels.get(e.getSport() + "-" + e.getLevelNo());
            int minHours = lv == null ? 0 : lv.getMinHours();
            int hours = student.getTotalHours() == null ? 0 : student.getTotalHours();
            Map<String, Object> m = baseExam(e, refs.userNames(), appliedCount());
            m.put("minHours", minHours);
            m.put("myHours", hours);
            String reason = null;
            boolean ok = true;
            int current = student.getCurrentLevel() == null ? 0 : student.getCurrentLevel();
            if (e.getLevelNo() > current + 1) {
                ok = false;
                reason = "需先通过" + Refs.levelName(current + 1) + "考级";
            } else if (hours < minHours) {
                ok = false;
                reason = "还差 " + (minHours - hours) + " 课时";
            } else {
                long applied = applyMapper.selectCount(Wrappers.<ExamApply>lambdaQuery()
                        .eq(ExamApply::getExamId, e.getId()).eq(ExamApply::getStudentId, studentId));
                if (applied > 0) {
                    ok = false;
                    reason = "已报名该场次";
                }
            }
            m.put("eligible", ok);
            m.put("reason", reason);
            list.add(m);
        }
        return list;
    }

    /* ==================== 成绩与证书 ==================== */

    public PageResult<Map<String, Object>> resultPage(Map<String, Object> q) {
        Long examId = Params.num(q.get("examId"));
        Integer passed = Params.intVal(q.get("passed"), null);
        String keyword = Params.str(q.get("keyword"));
        Map<Long, Student> students = refs.students();
        Map<Long, Exam> exams = refs.exams();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                .eq(examId != null, ExamResult::getExamId, examId)
                .eq(passed != null, ExamResult::getPassed, passed)
                .orderByDesc(ExamResult::getCreateTime))) {
            Student s = students.get(r.getStudentId());
            Exam e = exams.get(r.getExamId());
            if (keyword != null && (s == null || !s.getName().contains(keyword)) && !r.getCertNo().contains(keyword)) {
                continue;
            }
            rows.add(resultRow(r, s, e));
        }
        return slice(rows, q);
    }

    /** 待评定名单：已缴费且尚未出成绩的报名 */
    public List<Map<String, Object>> scoringList(Long examId) {
        Map<Long, Student> students = refs.students();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ExamApply a : applyMapper.selectList(Wrappers.<ExamApply>lambdaQuery()
                .eq(ExamApply::getExamId, examId)
                .eq(ExamApply::getPayStatus, PAY_DONE))) {
            Student s = students.get(a.getStudentId());
            if (s == null) {
                continue;
            }
            long done = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                    .eq(ExamResult::getExamId, examId).eq(ExamResult::getStudentId, s.getId()));
            if (done > 0) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("applyId", a.getId());
            m.put("studentId", s.getId());
            m.put("studentName", s.getName());
            m.put("studentNo", s.getStudentNo());
            m.put("currentLevel", s.getCurrentLevel());
            m.put("totalHours", s.getTotalHours());
            m.put("avatar", s.getAvatar());
            rows.add(m);
        }
        return rows;
    }

    /**
     * 录入成绩（教练 / 机构）。
     * 通过则自动生成证书编号 + 证书 PDF，并把学员当前级别推进到该场次级别。
     */
    @Transactional
    public Map<String, Object> score(Map<String, Object> body) {
        Long examId = Params.num(body.get("examId"));
        Long studentId = Params.num(body.get("studentId"));
        BigDecimal value = Params.decimal(body.get("score"), "0");
        Exam exam = examMapper.selectById(examId);
        if (exam == null) {
            throw new BizException(404, "考级场次不存在");
        }
        ExamApply apply = applyMapper.selectOne(Wrappers.<ExamApply>lambdaQuery()
                .eq(ExamApply::getExamId, examId).eq(ExamApply::getStudentId, studentId).last("limit 1"));
        if (apply == null) {
            throw new BizException(400, "该学员未报名此场次");
        }
        if (apply.getPayStatus() == null || apply.getPayStatus() != PAY_DONE) {
            throw new BizException(400, "该学员未完成缴费，不能录入成绩");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
            throw new BizException(400, "成绩需在 0-100 之间");
        }
        boolean passed = value.compareTo(PASS_SCORE) >= 0;

        ExamResult exist = resultMapper.selectOne(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getExamId, examId).eq(ExamResult::getStudentId, studentId).last("limit 1"));
        ExamResult result = exist == null ? new ExamResult() : exist;
        result.setExamId(examId);
        result.setStudentId(studentId);
        result.setApplyId(apply.getId());
        result.setScore(value);
        result.setPassed(passed ? 1 : 0);
        result.setComment(Params.str(body.get("comment")));
        result.setScoreTime(LocalDateTime.now());

        if (passed) {
            Student student = studentMapper.selectById(studentId);
            String levelName = exam.getSport() + Refs.levelName(exam.getLevelNo());
            String certNo = nextCertNo();
            String certUrl = certService.issue(certNo, student.getName(), exam.getSport(), levelName,
                    value, exam.getExamDate());
            result.setCertNo(certNo);
            result.setCertUrl(certUrl);
            // 级别推进：只升不降
            if (student.getCurrentLevel() == null || student.getCurrentLevel() < exam.getLevelNo()) {
                Student patch = new Student();
                patch.setId(studentId);
                patch.setCurrentLevel(exam.getLevelNo());
                studentMapper.updateById(patch);
            }
        }
        if (exist == null) {
            resultMapper.insert(result);
        } else {
            resultMapper.updateById(result);
        }

        ExamApply applyPatch = new ExamApply();
        applyPatch.setId(apply.getId());
        applyPatch.setResultStatus(passed ? RES_PASS : RES_FAIL);
        applyMapper.updateById(applyPatch);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("resultId", result.getId());
        data.put("passed", passed);
        data.put("certNo", result.getCertNo());
        data.put("certUrl", result.getCertUrl());
        return data;
    }

    /** 为已通过但未发证的成绩补发证书 */
    @Transactional
    public Map<String, Object> issueCert(Long resultId) {
        ExamResult r = resultMapper.selectById(resultId);
        if (r == null) {
            throw new BizException(404, "成绩记录不存在");
        }
        if (r.getPassed() == null || r.getPassed() != 1) {
            throw new BizException(400, "未通过的成绩不生成证书");
        }
        if (r.getCertNo() != null && r.getCertUrl() != null) {
            throw new BizException(400, "该成绩已发证：" + r.getCertNo());
        }
        Student s = studentMapper.selectById(r.getStudentId());
        Exam e = examMapper.selectById(r.getExamId());
        String certNo = nextCertNo();
        String certUrl = certService.issue(certNo, s.getName(), e.getSport(),
                e.getSport() + Refs.levelName(e.getLevelNo()), r.getScore(), e.getExamDate());
        ExamResult patch = new ExamResult();
        patch.setId(resultId);
        patch.setCertNo(certNo);
        patch.setCertUrl(certUrl);
        resultMapper.updateById(patch);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("certNo", certNo);
        data.put("certUrl", certUrl);
        return data;
    }

    public PageResult<Map<String, Object>> certPage(Map<String, Object> q) {
        String keyword = Params.str(q.get("keyword"));
        String sport = Params.str(q.get("sport"));
        Map<Long, Student> students = refs.students();
        Map<Long, Exam> exams = refs.exams();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ExamResult r : resultMapper.selectList(Wrappers.<ExamResult>lambdaQuery()
                .isNotNull(ExamResult::getCertNo)
                .orderByDesc(ExamResult::getScoreTime))) {
            Student s = students.get(r.getStudentId());
            Exam e = exams.get(r.getExamId());
            if (sport != null && (e == null || !sport.equals(e.getSport()))) {
                continue;
            }
            if (keyword != null && !r.getCertNo().contains(keyword)
                    && (s == null || !s.getName().contains(keyword))) {
                continue;
            }
            Map<String, Object> m = resultRow(r, s, e);
            m.put("certUrl", r.getCertUrl());
            rows.add(m);
        }
        return slice(rows, q);
    }

    /** 证书在线验真（公开接口）：按编号返回学员、级别、得分、发证日期 */
    public Map<String, Object> verify(String certNo) {
        ExamResult r = resultMapper.selectOne(Wrappers.<ExamResult>lambdaQuery()
                .eq(ExamResult::getCertNo, certNo).last("limit 1"));
        if (r == null || r.getPassed() == null || r.getPassed() != 1) {
            throw new BizException(404, "证书编号不存在或已作废");
        }
        Student s = studentMapper.selectById(r.getStudentId());
        Exam e = examMapper.selectById(r.getExamId());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("valid", true);
        m.put("certNo", certNo);
        m.put("studentName", s == null ? "—" : s.getName());
        m.put("sport", e == null ? "—" : e.getSport());
        m.put("levelName", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()));
        m.put("score", r.getScore());
        m.put("examDate", e == null ? null : e.getExamDate());
        m.put("issueDate", r.getScoreTime() == null ? null : r.getScoreTime().toLocalDate());
        m.put("orgName", "成都跃芽体育文化发展有限公司");
        return m;
    }

    /** 下一张证书编号：JS-年份-四位流水 */
    public synchronized String nextCertNo() {
        String prefix = "JS-" + LocalDate.now().getYear() + "-";
        long count = resultMapper.selectCount(Wrappers.<ExamResult>lambdaQuery()
                .likeRight(ExamResult::getCertNo, prefix));
        return prefix + String.format("%04d", count + 1);
    }

    /* ==================== 内部工具 ==================== */

    private Map<String, Object> baseExam(Exam e, Map<Long, String> users, Map<Long, Long> appliedMap) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("examNo", e.getExamNo());
        m.put("sport", e.getSport());
        m.put("levelNo", e.getLevelNo());
        m.put("levelName", Refs.levelName(e.getLevelNo()));
        m.put("levelText", e.getSport() + Refs.levelName(e.getLevelNo()));
        m.put("examDate", e.getExamDate());
        m.put("startTime", e.getStartTime());
        m.put("venue", e.getVenue());
        m.put("quota", e.getQuota());
        m.put("applied", appliedMap.getOrDefault(e.getId(), 0L));
        m.put("examinerId", e.getExaminerId());
        m.put("examinerName", users.getOrDefault(e.getExaminerId(), "—"));
        m.put("status", e.getStatus());
        m.put("createTime", e.getCreateTime());
        return m;
    }

    private Map<String, Object> resultRow(ExamResult r, Student s, Exam e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("studentId", r.getStudentId());
        m.put("studentName", s == null ? "—" : s.getName());
        m.put("studentNo", s == null ? "" : s.getStudentNo());
        m.put("sport", e == null ? "—" : e.getSport());
        m.put("levelNo", e == null ? null : e.getLevelNo());
        m.put("levelText", e == null ? "—" : e.getSport() + Refs.levelName(e.getLevelNo()));
        m.put("examId", r.getExamId());
        m.put("examDate", e == null ? null : e.getExamDate());
        m.put("score", r.getScore());
        m.put("passed", r.getPassed());
        m.put("comment", r.getComment());
        m.put("certNo", r.getCertNo());
        m.put("certUrl", r.getCertUrl());
        m.put("scoreTime", r.getScoreTime());
        return m;
    }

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
