package com.yuntu.sport.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yuntu.sport.entity.Course;
import com.yuntu.sport.entity.Exam;
import com.yuntu.sport.entity.SportLevel;
import com.yuntu.sport.entity.Student;
import com.yuntu.sport.entity.SysUser;
import com.yuntu.sport.mapper.CourseMapper;
import com.yuntu.sport.mapper.ExamMapper;
import com.yuntu.sport.mapper.SportLevelMapper;
import com.yuntu.sport.mapper.StudentMapper;
import com.yuntu.sport.mapper.SysUserMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 关联数据缓存（单次请求内使用）：把 id → 名称 的转换集中在一处，
 * 避免每个列表接口都写一遍 join，也保证「学员姓名」「教练姓名」在各页面口径一致。
 *
 * 数据量是教学演示规模（几十到几百行），一次全量加载再内存匹配比写 XML join 更直观。
 */
@Component
public class Refs {

    private static final String[] CN_NUM = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private ExamMapper examMapper;
    @Resource
    private SportLevelMapper levelMapper;

    public Map<Long, String> userNames() {
        return userMapper.selectList(Wrappers.<SysUser>lambdaQuery().select(SysUser::getId, SysUser::getRealName))
                .stream().collect(Collectors.toMap(SysUser::getId, u -> u.getRealName() == null ? "" : u.getRealName(),
                        (a, b) -> a));
    }

    public Map<Long, String> avatars() {
        Map<Long, String> m = new HashMap<>();
        for (SysUser u : userMapper.selectList(Wrappers.<SysUser>lambdaQuery())) {
            m.put(u.getId(), u.getAvatar());
        }
        return m;
    }

    public Map<Long, Student> students() {
        return studentMapper.selectList(Wrappers.<Student>lambdaQuery())
                .stream().collect(Collectors.toMap(Student::getId, Function.identity(), (a, b) -> a));
    }

    public List<Student> studentList() {
        return studentMapper.selectList(Wrappers.<Student>lambdaQuery());
    }

    public Map<Long, Course> courses() {
        return courseMapper.selectList(Wrappers.<Course>lambdaQuery())
                .stream().collect(Collectors.toMap(Course::getId, Function.identity(), (a, b) -> a));
    }

    public Map<Long, Exam> exams() {
        return examMapper.selectList(Wrappers.<Exam>lambdaQuery())
                .stream().collect(Collectors.toMap(Exam::getId, Function.identity(), (a, b) -> a));
    }

    /** key = sport + "-" + levelNo */
    public Map<String, SportLevel> levels() {
        return levelMapper.selectList(Wrappers.<SportLevel>lambdaQuery())
                .stream().collect(Collectors.toMap(l -> l.getSport() + "-" + l.getLevelNo(), Function.identity(), (a, b) -> a));
    }

    public String levelLabel(String sport, Integer levelNo) {
        if (levelNo == null) {
            return "—";
        }
        return sport + levelName(levelNo);
    }

    /** 级别序号 → 中文序号（1→一），用于「篮球三级」这类展示 */
    public static String levelName(Integer levelNo) {
        if (levelNo == null || levelNo < 0) {
            return "";
        }
        if (levelNo < CN_NUM.length) {
            return CN_NUM[levelNo] + "级";
        }
        return levelNo + "级";
    }
}
