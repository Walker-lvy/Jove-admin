package com.jove.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.job.domain.entity.SysJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysJobMapper extends BaseMapper<SysJob> {
}
