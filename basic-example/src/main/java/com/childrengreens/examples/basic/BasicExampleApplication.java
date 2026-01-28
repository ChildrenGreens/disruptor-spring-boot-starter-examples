package com.childrengreens.examples.basic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 基础示例应用
 * 演示 disruptor-spring-boot-starter 的基本用法：
 * 1. 简单的事件发布
 * 2. 事件订阅处理
 */
@SpringBootApplication
public class BasicExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(BasicExampleApplication.class, args);
    }
}
