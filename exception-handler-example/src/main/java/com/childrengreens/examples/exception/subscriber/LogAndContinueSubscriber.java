package com.childrengreens.examples.exception.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.disruptor.annotation.ExceptionPolicy;
import com.childrengreens.examples.exception.event.TestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * LOG_AND_CONTINUE 策略订阅者
 * 异常时记录日志并继续处理下一个事件
 * 适用于非关键事件，允许丢失部分事件
 */
@Slf4j
@Component
public class LogAndContinueSubscriber {

    @DisruptorSubscriber(ring = "log-continue-ring", exceptionPolicy = ExceptionPolicy.LOG_AND_CONTINUE)
    public void onEvent(TestEvent event) {
        log.info("[LOG_AND_CONTINUE] 收到事件: eventId={}, shouldFail={}",
                event.getEventId(), event.isShouldFail());

        if (event.isShouldFail()) {
            throw new RuntimeException("模拟异常: 事件处理失败 - " + event.getEventId());
        }

        log.info("[LOG_AND_CONTINUE] 事件处理成功: {}", event.getEventId());
    }
}
