package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 角色数据权限分配请求体
 *
 * @author jove
 */
@Data
public class SysRoleDataScopeBody {

    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    @NotNull(message = "数据权限不能为空")
    private Integer dataScope;

    /** 自定义数据权限时关联的部门ID列表 */
    private List<Long> deptIds;
}
