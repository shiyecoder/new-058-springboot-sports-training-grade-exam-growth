package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 级别标准：项目 + 级别的最低课时、达标要求与考级费用。
 */
@Data
@TableName("sport_level")
public class SportLevel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sport;

    private Integer levelNo;

    private String name;

    private String requirements;

    private Integer minHours;

    private BigDecimal fee;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
