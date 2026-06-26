package com.jove.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.job.domain.entity.SysJobLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调度日志 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysJobLogMapper extends BaseMapper<SysJobLog> {
}
