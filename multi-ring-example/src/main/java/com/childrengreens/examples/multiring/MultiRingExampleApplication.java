package com.childrengreens.examples.multiring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 多环配置示例应用
 * 演示如何配置和使用多个 RingBuffer：
 * 1. 订单环 (order-ring) - 处理订单相关事件
 * 2. 支付环 (payment-ring) - 处理支付相关事件
 * 3. 通知环 (notification-ring) - 处理通知相关事件
 *
 * 不同的环可以有不同的配置，适用于不同的业务场景
 */
@SpringBootApplication
public class MultiRingExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiRingExampleApplication.class, args);
    }
}
