package com.jove.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 异步任务线程池配置
 *
 * <p>对应 yml 配置前缀 {@code jove.async.log-executor}</p>
 *
 * @author jove
 */
@Data
@Component
@ConfigurationProperties(prefix = "jove.async.log-executor")
public class AsyncProperties {

    /** 核心线程数 */
    private int coreSize = 4;

    /** 最大线程数 */
    private int maxSize = 8;

    /** 队列容量 */
    private int queueCapacity = 1024;

    /** 线程名前缀 */
    private String threadNamePrefix = "log-async-";

    /** 空闲线程存活时间(秒) */
    private int keepAliveSeconds = 60;
}
