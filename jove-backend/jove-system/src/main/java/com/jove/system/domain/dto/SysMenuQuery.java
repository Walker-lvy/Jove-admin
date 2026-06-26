package com.jove.system.domain.dto;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单查询条件
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMenuQuery extends PageQuery {
    private String menuName;
    private Integer status;

    /**
     * 父菜单ID。
     * <ul>
     *   <li>不传 / null：不过滤，返回全部（用于拼树）</li>
     *   <li>0：顶级菜单</li>
     *   <li>其它值：该节点的直接子级</li>
     * </ul>
     */
    private Long parentId;
}
