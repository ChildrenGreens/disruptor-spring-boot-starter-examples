package com.childrengreens.examples.exception;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 异常处理示例应用
 * 演示不同的异常处理策略：
 *
 * 1. LOG_AND_CONTINUE - 记录日志并继续处理下一个事件
 * 2. LOG_AND_HALT - 记录日志并停止处理
 * 3. IGNORE - 忽略异常继续处理
 * 4. CUSTOM - 自定义异常处理器
 *
 * 根据业务场景选择合适的异常处理策略：
 * - 非关键事件：LOG_AND_CONTINUE
 * - 关键事件需要人工介入：LOG_AND_HALT
 * - 可忽略的事件：IGNORE
 * - 需要特殊处理：CUSTOM
 */
@SpringBootApplication
public class ExceptionHandlerExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExceptionHandlerExampleApplication.class, args);
    }
}
