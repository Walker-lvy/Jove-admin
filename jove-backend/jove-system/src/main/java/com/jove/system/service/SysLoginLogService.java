package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.system.domain.dto.SysLoginLogQuery;
import com.jove.system.domain.entity.SysLoginLog;
import com.jove.system.mapper.SysLoginLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录日志服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysLoginLogService {

    private final SysLoginLogMapper sysLoginLogMapper;

    /**
     * 记录登录日志
     */
    public void recordLoginLog(SysLoginLog loginLog) {
        sysLoginLogMapper.insert(loginLog);
    }

    /**
     * 分页查询登录日志
     */
    public PageResult<SysLoginLog> page(SysLoginLogQuery query) {
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<SysLoginLog>()
                .like(StrUtil.isNotBlank(query.getUsername()), SysLoginLog::getUsername, query.getUsername())
                .like(StrUtil.isNotBlank(query.getLoginIp()), SysLoginLog::getLoginIp, query.getLoginIp())
                .eq(query.getStatus() != null, SysLoginLog::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysLoginLog::getLoginTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysLoginLog::getLoginTime, query.getEndTime())
                .orderByDesc(SysLoginLog::getId);

        Page<SysLoginLog> page = sysLoginLogMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal());
    }

    /**
     * 清空登录日志
     */
    public void clean() {
        sysLoginLogMapper.cleanAll();
    }
}
