package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.common.core.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典实体
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BasePO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父节点ID（0=顶级） */
    private Long parentId;

    /** 节点类型：1=字典类型 2=字典数据 */
    private Integer nodeType;

    /** 字典名称 */
    private String dictName;

    /** 字典类型编码（仅类型节点使用） */
    private String dictType;

    /** 字典键值（仅数据节点使用） */
    private String dictValue;

    /** CSS样式类 */
    private String cssClass;

    /** 列表回显样式 */
    private String listClass;

    /** 排序 */
    private Integer sort;

    /** 状态：0=停用 1=正常 */
    private Integer status;

    /** 是否默认值 */
    private Integer isDefault;

    /** 是否系统内置 */
    private Integer isSystem;

    /** 备注 */
    private String remark;
}
