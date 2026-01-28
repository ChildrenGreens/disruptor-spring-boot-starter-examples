package com.childrengreens.examples.exception.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.disruptor.annotation.ExceptionPolicy;
import com.childrengreens.examples.exception.event.TestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * LOG_AND_HALT 策略订阅者
 * 异常时记录日志并停止处理
 * 适用于关键事件，需要人工介入处理
 */
@Slf4j
@Component
public class LogAndHaltSubscriber {

    @DisruptorSubscriber(ring = "log-halt-ring", exceptionPolicy = ExceptionPolicy.THROW)
    public void onEvent(TestEvent event) {
        log.info("[LOG_AND_HALT] 收到事件: eventId={}, shouldFail={}",
                event.getEventId(), event.isShouldFail());

        if (event.isShouldFail()) {
            throw new RuntimeException("模拟异常: 关键事件处理失败 - " + event.getEventId());
        }

        log.info("[LOG_AND_HALT] 事件处理成功: {}", event.getEventId());
    }
}
