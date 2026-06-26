package com.jove.system.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRoleQuery extends PageQuery {
    private String roleName;
    private String roleKey;
    private Integer status;
}
