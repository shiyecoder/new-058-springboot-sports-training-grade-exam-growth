package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 考级报名：含缴费状态与考试结果状态，报名号唯一。
 */
@Data
@TableName("exam_apply")
public class ExamApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String applyNo;

    private Long examId;

    private Long studentId;

    private BigDecimal fee;

    private Integer payStatus;

    private LocalDateTime payTime;

    private Integer resultStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
