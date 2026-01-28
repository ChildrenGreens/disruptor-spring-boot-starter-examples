package com.childrengreens.examples.batch.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.batch.event.LogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 日志批处理订阅者
 * 使用 batch = true 启用批处理模式
 * 批处理模式下，订阅者方法接收的是事件列表而非单个事件
 */
@Slf4j
@Component
public class LogBatchSubscriber {

    /**
     * 批量处理日志事件
     * 方法签名接收 List<LogEvent> 而不是单个 LogEvent
     *
     * @param events 日志事件列表
     */
    @DisruptorSubscriber(ring = "log-ring", batch = true)
    public void onLogEventBatch(List<LogEvent> events) {
        log.info("[批处理] 收到 {} 条日志事件，开始批量处理...", events.size());

        // 模拟批量写入数据库
        StringBuilder batch = new StringBuilder();
        for (LogEvent event : events) {
            batch.append(String.format("[%s] %s - %s%n",
                    event.getLevel(),
                    event.getSource(),
                    event.getMessage()));
        }

        // 实际应用中可以批量写入数据库或发送到日志服务
        log.info("[批处理] 批量日志内容:\n{}", batch);
        log.info("[批处理] 完成 {} 条日志的批量处理", events.size());
    }
}
