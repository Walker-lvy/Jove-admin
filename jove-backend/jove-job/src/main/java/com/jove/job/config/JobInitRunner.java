package com.jove.job.config;

import com.jove.job.domain.entity.SysJob;
import com.jove.job.service.SysJobService;
import com.jove.job.util.ScheduleUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时加载数据库中的定时任务到 Quartz
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JobInitRunner implements ApplicationRunner {

    private final SysJobService sysJobService;
    private final ScheduleUtils scheduleUtils;

    @Override
    public void run(ApplicationArguments args) {
        List<SysJob> jobs = sysJobService.listAll();
        for (SysJob job : jobs) {
            try {
                scheduleUtils.createScheduleJob(job);
                log.info("定时任务已加载 - id={}, name={}, cron={}", job.getId(), job.getJobName(), job.getCronExpression());
            } catch (SchedulerException e) {
                log.error("定时任务加载失败 - id={}, name={}", job.getId(), job.getJobName(), e);
            }
        }
    }
}
