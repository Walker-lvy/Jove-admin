package com.jove.job.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.job.domain.dto.SysJobLogQuery;
import com.jove.job.domain.entity.SysJobLog;
import com.jove.job.mapper.SysJobLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 调度日志服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysJobLogService {

    private final SysJobLogMapper sysJobLogMapper;

    public PageResult<SysJobLog> page(SysJobLogQuery query) {
        LambdaQueryWrapper<SysJobLog> wrapper = new LambdaQueryWrapper<SysJobLog>()
                .like(StrUtil.isNotBlank(query.getJobName()), SysJobLog::getJobName, query.getJobName())
                .eq(StrUtil.isNotBlank(query.getJobGroup()), SysJobLog::getJobGroup, query.getJobGroup())
                .eq(query.getStatus() != null, SysJobLog::getStatus, query.getStatus())
                .orderByDesc(SysJobLog::getId);

        Page<SysJobLog> page = sysJobLogMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal());
    }

    public void saveLog(SysJobLog jobLog) {
        sysJobLogMapper.insert(jobLog);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        sysJobLogMapper.deleteByIds(ids);
    }

    @Transactional(rollbackFor = Exception.class)
    public void clean() {
        sysJobLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
