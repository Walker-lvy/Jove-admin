package com.jove.job.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 调度日志查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysJobLogQuery extends PageQuery {

    private String jobName;

    private String jobGroup;

    private Integer status;
}
