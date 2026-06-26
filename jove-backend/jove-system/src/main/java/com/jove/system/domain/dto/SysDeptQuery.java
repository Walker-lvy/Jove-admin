package com.jove.system.domain.dto;

import lombok.Data;

/**
 * 部门查询条件
 *
 * @author jove
 */
@Data
public class SysDeptQuery {

    /** 部门名称 */
    private String deptName;

    /** 状态 */
    private Integer status;
}
