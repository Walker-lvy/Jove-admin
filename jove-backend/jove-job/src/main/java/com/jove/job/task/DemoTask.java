package com.jove.job.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 演示定时任务
 * <p>
 * 后台配置调用目标：demoTask.run()
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component("demoTask")
public class DemoTask {

    public void run() {
        log.info("[演示任务] 定时任务执行成功");
    }

    public void runWithMessage(String message) {
        log.info("[演示任务] 收到参数: {}", message);
    }
}
