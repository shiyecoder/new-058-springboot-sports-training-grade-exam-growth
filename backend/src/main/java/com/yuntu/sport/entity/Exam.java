package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考级安排：按项目与级别安排场次、名额与主考。
 */
@Data
@TableName("exam")
public class Exam {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String examNo;

    private String sport;

    private Integer levelNo;

    private LocalDate examDate;

    private String startTime;

    private String venue;

    private Integer quota;

    private Integer applied;

    private Long examinerId;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
