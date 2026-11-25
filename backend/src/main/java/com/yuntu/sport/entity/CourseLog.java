package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 上课记录：教练打卡写入，一次课一条，累计到 student.total_hours。
 */
@Data
@TableName("course_log")
public class CourseLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long courseId;

    private LocalDate classDate;

    private String startTime;

    private BigDecimal hours;

    private String skills;

    private String comment;

    private Long coachId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
