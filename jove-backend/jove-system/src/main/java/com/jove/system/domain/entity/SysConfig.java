package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统配置参数实体
 * <p>sys_config 表无 deleted 字段，不继承 BasePO，物理删除</p>
 *
 * @author jove
 */
@Data
@TableName("sys_config")
public class SysConfig implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 参数名称 */
    private String configName;

    /** 参数键名（唯一） */
    private String configKey;

    /** 参数键值 */
    private String configValue;

    /** 是否内置（Y-是, N-否） */
    private String configType;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
