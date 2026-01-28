package com.childrengreens.examples.batch.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.batch.event.LogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 单条处理订阅者（对比用）
 * 订阅同一个 ring，但不使用批处理
 * 用于对比批处理和单条处理的区别
 */
@Slf4j
@Component
public class SingleProcessSubscriber {

    /**
     * 单条处理日志事件
     * 作为对比，展示传统的逐条处理方式
     *
     * @param event 日志事件
     */
    @DisruptorSubscriber(ring = "single-ring")
    public void onLogEvent(LogEvent event) {
        log.info("[单条处理] 收到日志事件: logId={}, level={}, message={}",
                event.getLogId(),
                event.getLevel(),
                event.getMessage());

        // 模拟单条写入数据库
        saveToDatabase(event);
    }

    private void saveToDatabase(LogEvent event) {
        // 实际应用中这里会有数据库操作
        log.debug("[单条处理] 保存日志到数据库: {}", event.getLogId());
    }
}
