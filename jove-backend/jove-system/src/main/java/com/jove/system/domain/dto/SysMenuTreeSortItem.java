package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SysMenuTreeSortItem {

    @NotNull(message = "菜单ID不能为空")
    private Long id;

    private Long parentId;

    @NotNull(message = "排序值不能为空")
    private Integer sort;
}
