package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 系统配置表单
 *
 * @author jove
 */
@Data
public class SysConfigForm {

    private Long id;

    @NotBlank(message = "参数名称不能为空")
    @Size(max = 128, message = "参数名称长度不能超过128个字符")
    private String configName;

    @NotBlank(message = "参数键名不能为空")
    @Size(max = 128, message = "参数键名长度不能超过128个字符")
    private String configKey;

    @Size(max = 500, message = "参数键值长度不能超过500个字符")
    private String configValue;

    private String configType;

    private String remark;
}
