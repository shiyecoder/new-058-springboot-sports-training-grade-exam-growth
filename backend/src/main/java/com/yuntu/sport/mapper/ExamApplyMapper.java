package com.yuntu.sport.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuntu.sport.entity.ExamApply;
import org.apache.ibatis.annotations.Mapper;

/** ExamApply 数据访问：单表 CRUD 走 BaseMapper，复杂统计在 Service 用 QueryWrapper 组装 */
@Mapper
public interface ExamApplyMapper extends BaseMapper<ExamApply> {
}
