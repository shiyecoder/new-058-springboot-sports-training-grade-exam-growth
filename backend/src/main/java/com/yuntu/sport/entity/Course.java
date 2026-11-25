package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程（班期）：与项目级别绑定，page 列出后由家长报名、机构审核。
 */
@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String courseNo;

    private String name;

    private String sport;

    private Integer levelNo;

    private Long coachId;

    private String venue;

    private Integer weeks;

    private Integer hoursPerWeek;

    private BigDecimal fee;

    private Integer capacity;

    private Integer enrolled;

    private String cover;

    private String intro;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
