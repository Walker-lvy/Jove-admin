package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典表单
 *
 * @author jove
 */
@Data
public class SysDictForm {

    private Long id;

    /** 父节点ID */
    private Long parentId;

    /** 节点类型：1=字典类型 2=字典数据 */
    private Integer nodeType;

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 128, message = "字典名称长度不能超过128个字符")
    private String dictName;

    /** 字典类型编码（nodeType=1 时必填） */
    @Size(max = 128, message = "字典类型长度不能超过128个字符")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]*$", message = "字典类型必须以字母开头，且只能包含字母、数字和下划线")
    private String dictType;

    /** 字典键值（nodeType=2 时必填） */
    private String dictValue;

    private String cssClass;
    private String listClass;
    private Integer sort;
    private Integer status;
    private Integer isDefault;
    private String remark;
}
