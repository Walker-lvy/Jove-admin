package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户状态变更请求体
 *
 * @author jove
 */
@Data
public class SysUserStatusBody {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
