package com.jove.job.domain.dto;

import com.jove.common.constants.ScheduleConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 定时任务表单
 *
 * @author jove
 */
@Data
public class SysJobForm {

    private Long id;

    @NotBlank(message = "任务名称不能为空")
    @Size(max = 64, message = "任务名称长度不能超过64")
    private String jobName;

    @NotBlank(message = "任务组名不能为空")
    @Size(max = 64, message = "任务组名长度不能超过64")
    private String jobGroup = ScheduleConstants.DEFAULT_JOB_GROUP;

    @NotBlank(message = "调用目标不能为空")
    @Size(max = 500, message = "调用目标长度不能超过500")
    private String invokeTarget;

    @NotBlank(message = "Cron表达式不能为空")
    @Size(max = 128, message = "Cron表达式长度不能超过128")
    private String cronExpression;

    /** 错失执行策略（1-立即执行, 2-执行一次, 3-放弃执行） */
    private Integer misfirePolicy = 1;

    /** 是否允许并发（0-禁止, 1-允许） */
    private Integer concurrent = ScheduleConstants.CONCURRENT_YES;

    /** 状态（0-正常, 1-暂停） */
    private Integer status;

    @Size(max = 500, message = "备注长度不能超过500")
    private String remark;
}
