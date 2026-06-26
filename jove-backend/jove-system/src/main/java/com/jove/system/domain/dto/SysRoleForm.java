package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 角色表单
 *
 * @author jove
 */
@Data
public class SysRoleForm {

    private Long id;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    @NotBlank(message = "角色标识不能为空")
    private String roleKey;

    private Integer sort;
    private Integer dataScope;
    private Integer status;
    private String remark;

    /** 关联菜单ID列表 */
    private List<Long> menuIds;

    /** 数据权限-关联部门ID列表（dataScope=2 时使用） */
    private List<Long> deptIds;
}
