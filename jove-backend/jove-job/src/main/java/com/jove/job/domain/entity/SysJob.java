package com.jove.job.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务
 *
 * @author jove
 */
@Data
@TableName("sys_job")
public class SysJob {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String jobName;

    private String jobGroup;

    /** 调用目标，如 demoTask.run() */
    private String invokeTarget;

    /** Cron 表达式 */
    private String cronExpression;

    /** 错失执行策略（1-立即执行, 2-执行一次, 3-放弃执行） */
    private Integer misfirePolicy;

    /** 是否允许并发（0-禁止, 1-允许） */
    private Integer concurrent;

    /** 状态（0-正常, 1-暂停） */
    private Integer status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
