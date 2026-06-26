package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.common.core.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 岗位实体
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_post")
public class SysPost extends BasePO {

    private Long id;
    private String postCode;
    private String postName;
    private Integer sort;
    private Integer status;
    private String remark;
}
