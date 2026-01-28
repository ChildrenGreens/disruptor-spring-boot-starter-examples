package com.childrengreens.examples.waitstrategy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 等待策略示例应用
 * 演示不同的等待策略及其适用场景：
 *
 * 1. BLOCKING - 使用锁和条件变量，CPU 使用率低，延迟较高
 *    适用场景：CPU 资源有限、延迟要求不高的场景
 *
 * 2. YIELDING - 使用 Thread.yield()，在高吞吐量时表现良好
 *    适用场景：高吞吐量、有足够 CPU 核心的场景
 *
 * 3. BUSY_SPIN - 忙等待，最低延迟但 CPU 使用率最高
 *    适用场景：超低延迟要求、有专用 CPU 核心的场景
 *
 * 4. SLEEPING - 使用 sleep，平衡 CPU 使用和延迟
 *    适用场景：普通业务场景，平衡性能和资源消耗
 *
 * 5. PHASED_BACKOFF - 分阶段退避，自适应策略
 *    适用场景：负载波动大的场景
 */
@SpringBootApplication
public class WaitStrategyExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(WaitStrategyExampleApplication.class, args);
    }
}
