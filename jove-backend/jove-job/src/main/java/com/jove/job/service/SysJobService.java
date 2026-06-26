package com.jove.job.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.enums.JobStatusEnum;
import com.jove.common.exception.ServiceException;
import com.jove.job.domain.dto.SysJobForm;
import com.jove.job.domain.dto.SysJobQuery;
import com.jove.job.domain.entity.SysJob;
import com.jove.job.mapper.SysJobMapper;
import com.jove.job.util.JobInvokeUtil;
import com.jove.job.util.ScheduleUtils;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 定时任务服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysJobService {

    private final SysJobMapper sysJobMapper;
    private final ScheduleUtils scheduleUtils;

    public PageResult<SysJob> page(SysJobQuery query) {
        LambdaQueryWrapper<SysJob> wrapper = new LambdaQueryWrapper<SysJob>()
                .like(StrUtil.isNotBlank(query.getJobName()), SysJob::getJobName, query.getJobName())
                .eq(StrUtil.isNotBlank(query.getJobGroup()), SysJob::getJobGroup, query.getJobGroup())
                .eq(query.getStatus() != null, SysJob::getStatus, query.getStatus())
                .orderByDesc(SysJob::getId);

        Page<SysJob> page = sysJobMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal());
    }

    public List<SysJob> listAll() {
        return sysJobMapper.selectList(new LambdaQueryWrapper<SysJob>().orderByAsc(SysJob::getId));
    }

    public SysJob getById(Long id) {
        SysJob job = sysJobMapper.selectById(id);
        if (job == null) {
            throw new ServiceException("定时任务不存在");
        }
        return job;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysJobForm form) {
        validateJob(form);
        SysJob job = toEntity(form);
        if (job.getStatus() == null) {
            job.setStatus(JobStatusEnum.PAUSE.getCode());
        }
        sysJobMapper.insert(job);
        try {
            scheduleUtils.createScheduleJob(job);
        } catch (SchedulerException e) {
            throw new ServiceException("创建定时任务失败: " + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysJobForm form) {
        if (form.getId() == null) {
            throw new ServiceException("任务ID不能为空");
        }
        getById(form.getId());
        validateJob(form);
        SysJob job = toEntity(form);
        sysJobMapper.updateById(job);
        try {
            scheduleUtils.updateScheduleJob(job);
        } catch (SchedulerException e) {
            throw new ServiceException("更新定时任务失败: " + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            SysJob job = getById(id);
            try {
                scheduleUtils.deleteScheduleJob(job);
            } catch (SchedulerException e) {
                throw new ServiceException("删除定时任务失败: " + e.getMessage());
            }
            sysJobMapper.deleteById(id);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        SysJob job = getById(id);
        job.setStatus(status);
        sysJobMapper.updateById(job);
        try {
            if (JobStatusEnum.NORMAL.getCode() == status) {
                scheduleUtils.resumeJob(job);
            } else {
                scheduleUtils.pauseJob(job);
            }
        } catch (SchedulerException e) {
            throw new ServiceException("修改任务状态失败: " + e.getMessage());
        }
    }

    public void run(Long id) {
        SysJob job = getById(id);
        try {
            scheduleUtils.runJob(job);
        } catch (SchedulerException e) {
            throw new ServiceException("执行任务失败: " + e.getMessage());
        }
    }

    private void validateJob(SysJobForm form) {
        ScheduleUtils.validateCronExpression(form.getCronExpression());
        JobInvokeUtil.validateInvokeTarget(form.getInvokeTarget());
    }

    private SysJob toEntity(SysJobForm form) {
        SysJob job = new SysJob();
        BeanUtils.copyProperties(form, job);
        return job;
    }
}
