package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SysPostStatusBody {

    @NotNull(message = "岗位ID不能为空")
    private Long id;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
