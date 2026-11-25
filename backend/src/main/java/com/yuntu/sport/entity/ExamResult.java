package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 考级成绩：通过后写入证书编号与证书文件地址。
 */
@Data
@TableName("exam_result")
public class ExamResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long examId;

    private Long studentId;

    private Long applyId;

    private BigDecimal score;

    private Integer passed;

    private String comment;

    private String certNo;

    private String certUrl;

    private LocalDateTime scoreTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer deleted;

}
