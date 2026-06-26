package com.jove.system.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜单树选择 VO（简化版，用于角色管理等场景）
 *
 * @author jove
 */
@Data
public class SysMenuTreeSelectVo {

    private Long id;
    private String label;
    private List<SysMenuTreeSelectVo> children;
}
