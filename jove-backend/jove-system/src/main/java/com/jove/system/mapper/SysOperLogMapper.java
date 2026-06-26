package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysOperLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    @Delete("TRUNCATE TABLE sys_oper_log")
    void cleanAll();
}
