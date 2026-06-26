package com.jove.job.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务调度日志
 *
 * @author jove
 */
@Data
@TableName("sys_job_log")
public class SysJobLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String jobName;

    private String jobGroup;

    private String invokeTarget;

    private String jobMessage;

    /** 状态（0-成功, 1-失败） */
    private Integer status;

    private String exceptionInfo;

    private LocalDateTime createTime;
}
