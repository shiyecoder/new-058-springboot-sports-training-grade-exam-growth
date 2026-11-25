package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程报名：审核通过才计入在读，学费与状态随审核变更。
 */
@Data
@TableName("course_enroll")
public class CourseEnroll {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String enrollNo;

    private Long studentId;

    private Long courseId;

    private BigDecimal fee;

    private Integer status;

    private LocalDateTime auditTime;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
