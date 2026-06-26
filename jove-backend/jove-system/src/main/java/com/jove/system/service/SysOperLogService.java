package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.system.domain.dto.SysOperLogQuery;
import com.jove.system.domain.entity.SysOperLog;
import com.jove.system.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysOperLogService {

    private final SysOperLogMapper sysOperLogMapper;

    /**
     * 记录操作日志
     */
    public void recordLog(SysOperLog operLog) {
        sysOperLogMapper.insert(operLog);
    }

    /**
     * 分页查询操作日志
     */
    public PageResult<SysOperLog> page(SysOperLogQuery query) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<SysOperLog>()
                .like(StrUtil.isNotBlank(query.getTitle()), SysOperLog::getTitle, query.getTitle())
                .eq(query.getBusinessType() != null, SysOperLog::getBusinessType, query.getBusinessType())
                .like(StrUtil.isNotBlank(query.getOperName()), SysOperLog::getOperName, query.getOperName())
                .eq(query.getStatus() != null, SysOperLog::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysOperLog::getOperTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysOperLog::getOperTime, query.getEndTime())
                .orderByDesc(SysOperLog::getId);

        Page<SysOperLog> page = sysOperLogMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal());
    }

    /**
     * 清空操作日志
     */
    public void clean() {
        sysOperLogMapper.cleanAll();
    }
}
