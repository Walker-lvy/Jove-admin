package com.jove.job.util;

import cn.hutool.core.util.StrUtil;
import com.jove.common.constants.ScheduleConstants;
import com.jove.common.enums.JobMisfirePolicyEnum;
import com.jove.common.enums.JobStatusEnum;
import com.jove.common.exception.ServiceException;
import com.jove.job.domain.entity.SysJob;
import com.jove.job.quartz.DisallowConcurrentQuartzJob;
import com.jove.job.quartz.QuartzJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.stereotype.Component;

/**
 * Quartz 调度工具
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleUtils {

    private final Scheduler scheduler;

    /**
     * 创建定时任务
     */
    public void createScheduleJob(SysJob job) throws SchedulerException {
        Class<? extends Job> jobClass = getQuartzJobClass(job);
        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(getJobKey(job))
                .build();
        jobDetail.getJobDataMap().put(ScheduleConstants.TASK_PROPERTIES, job);

        CronScheduleBuilder cronBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());
        cronBuilder = handleMisfirePolicy(job.getMisfirePolicy(), cronBuilder);

        CronTrigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(getTriggerKey(job))
                .withSchedule(cronBuilder)
                .build();

        scheduler.scheduleJob(jobDetail, trigger);

        if (JobStatusEnum.PAUSE.getCode() == job.getStatus()) {
            scheduler.pauseJob(getJobKey(job));
        }
    }

    /**
     * 更新定时任务（先删后建）
     */
    public void updateScheduleJob(SysJob job) throws SchedulerException {
        deleteScheduleJob(job);
        createScheduleJob(job);
    }

    /**
     * 删除定时任务
     */
    public void deleteScheduleJob(SysJob job) throws SchedulerException {
        JobKey jobKey = getJobKey(job);
        if (scheduler.checkExists(jobKey)) {
            scheduler.deleteJob(jobKey);
        }
    }

    /**
     * 暂停任务
     */
    public void pauseJob(SysJob job) throws SchedulerException {
        scheduler.pauseJob(getJobKey(job));
    }

    /**
     * 恢复任务
     */
    public void resumeJob(SysJob job) throws SchedulerException {
        scheduler.resumeJob(getJobKey(job));
    }

    /**
     * 立即执行一次
     */
    public void runJob(SysJob job) throws SchedulerException {
        JobKey jobKey = getJobKey(job);
        if (!scheduler.checkExists(jobKey)) {
            createScheduleJob(job);
        }
        scheduler.triggerJob(jobKey, jobDetailDataMap(job));
    }

    /**
     * 校验 Cron 表达式
     */
    public static void validateCronExpression(String cronExpression) {
        if (StrUtil.isBlank(cronExpression)) {
            throw new ServiceException("Cron表达式不能为空");
        }
        if (!org.quartz.CronExpression.isValidExpression(cronExpression)) {
            throw new ServiceException("Cron表达式不正确");
        }
    }

    private JobKey getJobKey(SysJob job) {
        return JobKey.jobKey(ScheduleConstants.TASK_CLASS_NAME + job.getId(), job.getJobGroup());
    }

    private TriggerKey getTriggerKey(SysJob job) {
        return TriggerKey.triggerKey(ScheduleConstants.TASK_CLASS_NAME + job.getId(), job.getJobGroup());
    }

    private org.quartz.JobDataMap jobDetailDataMap(SysJob job) {
        org.quartz.JobDataMap dataMap = new org.quartz.JobDataMap();
        dataMap.put(ScheduleConstants.TASK_PROPERTIES, job);
        return dataMap;
    }

    @SuppressWarnings("unchecked")
    private Class<? extends Job> getQuartzJobClass(SysJob job) {
        return job.getConcurrent() != null && job.getConcurrent() == ScheduleConstants.CONCURRENT_NO
                ? DisallowConcurrentQuartzJob.class
                : QuartzJob.class;
    }

    private CronScheduleBuilder handleMisfirePolicy(Integer misfirePolicy, CronScheduleBuilder builder) {
        if (misfirePolicy == null) {
            return builder;
        }
        if (JobMisfirePolicyEnum.IGNORE_MISFIRES.getCode() == misfirePolicy) {
            return builder.withMisfireHandlingInstructionIgnoreMisfires();
        }
        if (JobMisfirePolicyEnum.FIRE_AND_PROCEED.getCode() == misfirePolicy) {
            return builder.withMisfireHandlingInstructionFireAndProceed();
        }
        if (JobMisfirePolicyEnum.DO_NOTHING.getCode() == misfirePolicy) {
            return builder.withMisfireHandlingInstructionDoNothing();
        }
        return builder;
    }
}
