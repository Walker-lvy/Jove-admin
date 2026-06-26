package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置视图对象
 *
 * @author jove
 */
@Data
public class SysConfigVo {

    private Long id;
    private String configName;
    private String configKey;
    private String configValue;
    private String configType;
    private String remark;
    private String createBy;
    private LocalDateTime createTime;
}
