package com.jove;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Jove 应用启动类
 *
 * @author jove
 */
@SpringBootApplication
@Slf4j
public class JoveApplication {

    public static void main(String[] args) {
        SpringApplication.run(JoveApplication.class, args);
        log.info("""
        
             ██╗ ██████╗ ██╗   ██╗███████╗
             ██║██╔═══██╗██║   ██║██╔════╝
             ██║██║   ██║██║   ██║█████╗
        ██   ██║██║   ██║╚██╗ ██╔╝██╔══╝
        ╚█████╔╝╚██████╔╝ ╚████╔╝ ███████╗
         ╚════╝  ╚═════╝   ╚═══╝  ╚══════╝
        
        ╔═══════════════════════════════════════╗
        ║        Jove 启动成功                    ║
        ║        Java + Vue 快速开发框架          ║
        ╚═══════════════════════════════════════╝
        """);
    }
}
