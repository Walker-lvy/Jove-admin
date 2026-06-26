package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 角色状态变更请求体
 *
 * @author jove
 */
@Data
public class SysRoleStatusBody {

    @NotNull(message = "角色ID不能为空")
    private Long id;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
