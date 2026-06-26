package com.jove.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

    private final AsyncProperties asyncProperties;

    private final MessagePushProperties messagePushProperties;

    public AsyncConfig(AsyncProperties asyncProperties, MessagePushProperties messagePushProperties) {
        this.asyncProperties = asyncProperties;
        this.messagePushProperties = messagePushProperties;
    }

    @Bean("logTaskExecutor")
    public Executor logTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(asyncProperties.getCoreSize());
        executor.setMaxPoolSize(asyncProperties.getMaxSize());
        executor.setQueueCapacity(asyncProperties.getQueueCapacity());
        executor.setKeepAliveSeconds(asyncProperties.getKeepAliveSeconds());
        executor.setThreadNamePrefix(asyncProperties.getThreadNamePrefix());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Bean("messagePushExecutor")
    public Executor messagePushExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(messagePushProperties.getCoreSize());
        executor.setMaxPoolSize(messagePushProperties.getMaxSize());
        executor.setQueueCapacity(messagePushProperties.getQueueCapacity());
        executor.setKeepAliveSeconds(messagePushProperties.getKeepAliveSeconds());
        executor.setThreadNamePrefix(messagePushProperties.getThreadNamePrefix());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
