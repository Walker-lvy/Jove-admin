package com.jove.system.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserQuery extends PageQuery {

    /** 部门ID */
    private Long deptId;

    /** 状态 */
    private Integer status;

    /** 关键字（用户名/昵称/手机号） */
    private String keyword;
}
