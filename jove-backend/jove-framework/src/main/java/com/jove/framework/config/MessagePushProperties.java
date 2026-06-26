package com.jove.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jove.message.push.executor")
public class MessagePushProperties {

    private int coreSize = 2;

    private int maxSize = 4;

    private int queueCapacity = 1024;

    private int keepAliveSeconds = 60;

    private String threadNamePrefix = "msg-push-";
}
