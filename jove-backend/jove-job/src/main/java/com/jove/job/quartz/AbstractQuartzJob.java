package com.jove.job.quartz;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.jove.common.constants.ScheduleConstants;
import com.jove.job.domain.entity.SysJob;
import com.jove.job.domain.entity.SysJobLog;
import com.jove.job.service.SysJobLogService;
import com.jove.job.util.JobInvokeUtil;
import com.jove.common.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

import java.time.LocalDateTime;

/**
 * Quartz 任务执行抽象类
 *
 * @author jove
 */
@Slf4j
public abstract class AbstractQuartzJob implements Job {

    @Override
    public void execute(JobExecutionContext context) {
        SysJob job = (SysJob) context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES);
        SysJobLog jobLog = buildJobLog(job);
        long start = System.currentTimeMillis();

        try {
            JobInvokeUtil.invokeMethod(job);
            jobLog.setStatus(0);
            jobLog.setJobMessage(job.getJobName() + " 执行成功，耗时 " + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            log.error("定时任务执行失败 - job={}", job.getJobName(), e);
            jobLog.setStatus(1);
            jobLog.setJobMessage(job.getJobName() + " 执行失败");
            jobLog.setExceptionInfo(ExceptionUtil.stacktraceToString(e, 2000));
        } finally {
            SpringUtils.getBean(SysJobLogService.class).saveLog(jobLog);
        }
    }

    private SysJobLog buildJobLog(SysJob job) {
        SysJobLog jobLog = new SysJobLog();
        jobLog.setJobName(job.getJobName());
        jobLog.setJobGroup(job.getJobGroup());
        jobLog.setInvokeTarget(job.getInvokeTarget());
        jobLog.setCreateTime(LocalDateTime.now());
        return jobLog;
    }
}
