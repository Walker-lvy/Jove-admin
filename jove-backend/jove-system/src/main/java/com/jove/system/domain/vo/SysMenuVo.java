package com.jove.system.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单 VO
 *
 * @author jove
 */
@Data
public class SysMenuVo {

    private Long id;
    private Long parentId;
    private String menuName;
    private String menuType;
    private String path;
    private String component;
    private String permission;
    private String icon;
    private Integer sort;
    private Integer visible;
    private Integer status;
    private Integer isFrame;
    private Integer isCache;
    private String queryParam;

    private List<SysMenuVo> children = new ArrayList<>();
}
