package com.childrengreens.examples.workmode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工作模式示例应用
 * 演示两种消费模式的区别：
 *
 * 1. MODE_HANDLER（广播模式）：
 *    - 每个订阅者都会收到所有事件
 *    - 适用于：日志记录、监控、审计等需要所有消费者都处理的场景
 *
 * 2. MODE_WORKER（竞争消费模式）：
 *    - 多个工作者竞争消费事件，每个事件只被一个工作者处理
 *    - 适用于：任务分发、负载均衡等场景
 */
@SpringBootApplication
public class WorkModeExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkModeExampleApplication.class, args);
    }
}
