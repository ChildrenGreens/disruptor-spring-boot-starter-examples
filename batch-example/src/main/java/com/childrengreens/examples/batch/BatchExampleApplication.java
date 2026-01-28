package com.childrengreens.examples.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 批处理示例应用
 * 演示如何使用批处理模式来提高事件处理的性能：
 *
 * 批处理的优势：
 * 1. 减少数据库交互次数（批量插入/更新）
 * 2. 减少网络调用开销（批量发送）
 * 3. 提高整体吞吐量
 *
 * 使用场景：
 * - 日志批量写入
 * - 数据批量入库
 * - 消息批量发送
 */
@SpringBootApplication
public class BatchExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(BatchExampleApplication.class, args);
    }
}
