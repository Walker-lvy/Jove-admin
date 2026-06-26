package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 字典视图对象
 *
 * @author jove
 */
@Data
public class SysDictVo {

    private Long id;
    private Long parentId;
    private Integer nodeType;
    private String dictName;
    private String dictType;
    private String dictValue;
    private String cssClass;
    private String listClass;
    private Integer sort;
    private Integer status;
    private Integer isDefault;
    private Integer isSystem;
    private String remark;
    private String createBy;
    private LocalDateTime createTime;
    private List<SysDictVo> children;
}
