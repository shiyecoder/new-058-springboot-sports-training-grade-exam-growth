package com.yuntu.sport.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 成长相册：家长端成长档案的「照片」来源。
 */
@Data
@TableName("student_photo")
public class StudentPhoto {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private String url;

    private String title;

    private LocalDate shootDate;

    private LocalDateTime createTime;

}
