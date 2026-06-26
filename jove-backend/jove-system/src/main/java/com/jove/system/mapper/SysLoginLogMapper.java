package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysLoginLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    @Delete("TRUNCATE TABLE sys_login_log")
    void cleanAll();
}
