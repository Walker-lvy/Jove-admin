package com.jove.system.domain.dto;

import lombok.Data;

/**
 * 字典查询条件
 *
 * @author jove
 */
@Data
public class SysDictQuery {

    /** 字典名称（模糊） */
    private String dictName;

    /** 字典类型编码（模糊） */
    private String dictType;

    /** 父节点ID */
    private Long parentId;

    /** 节点类型 */
    private Integer nodeType;

    /** 状态 */
    private Integer status;
}
