package com.jove.system.domain.dto;

import lombok.Data;

/**
 * 系统配置查询条件
 *
 * @author jove
 */
@Data
public class SysConfigQuery {

    /** 参数名称（模糊） */
    private String configName;

    /** 参数键名（模糊） */
    private String configKey;

    /** 是否内置 */
    private String configType;
}
