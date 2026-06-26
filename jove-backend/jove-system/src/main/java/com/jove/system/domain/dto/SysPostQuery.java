package com.jove.system.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysPostQuery extends PageQuery {

    private String postCode;
    private String postName;
    private Integer status;
}
