package com.jove.job.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 定时任务查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysJobQuery extends PageQuery {

    private String jobName;

    private String jobGroup;

    private Integer status;
}
