package com.childrengreens.examples.shutdown;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 优雅关闭示例应用
 * 演示 disruptor-spring-boot-starter 的优雅关闭功能：
 *
 * 关闭策略：
 * 1. DRAIN - 等待所有未处理事件处理完成后再关闭
 *    适用场景：不能丢失事件的关键业务
 *
 * 2. HALT - 立即停止，不等待未处理事件
 *    适用场景：可以丢失事件或需要快速关闭
 *
 * 配置项：
 * - shutdown-strategy: DRAIN 或 HALT
 * - shutdown-timeout: 关闭超时时间（秒）
 *
 * 测试方法：
 * 1. 启动应用
 * 2. 发布大量事件
 * 3. 发送 SIGTERM 信号或调用 /actuator/shutdown
 * 4. 观察关闭行为
 */
@SpringBootApplication
public class GracefulShutdownExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(GracefulShutdownExampleApplication.class, args);
    }
}
