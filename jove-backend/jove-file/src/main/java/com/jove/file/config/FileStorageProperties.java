package com.jove.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件存储配置
 *
 * @author jove
 */
@Data
@Component
@ConfigurationProperties(prefix = "jove.file.storage.local")
public class FileStorageProperties {

    /** 本地存储基础路径 */
    private String basePath = "./upload";
}
