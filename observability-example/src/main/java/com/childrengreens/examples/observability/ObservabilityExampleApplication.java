package com.childrengreens.examples.observability;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 可观测性示例应用
 * 演示 disruptor-spring-boot-starter 的监控和指标功能：
 *
 * 可用的指标：
 * 1. disruptor.ringbuffer.remainingCapacity - RingBuffer 剩余容量
 * 2. disruptor.ringbuffer.backlog - 未消费事件数量
 * 3. disruptor.publish.count - 已发布事件总数
 * 4. disruptor.consume.count - 已消费事件总数
 *
 * Actuator 端点：
 * - /actuator/disruptor - Disruptor 详细信息
 * - /actuator/metrics - 所有指标
 * - /actuator/prometheus - Prometheus 格式指标
 * - /actuator/health - 健康检查
 */
@SpringBootApplication
public class ObservabilityExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObservabilityExampleApplication.class, args);
    }
}
