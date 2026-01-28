package com.childrengreens.examples.exception.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.disruptor.annotation.ExceptionPolicy;
import com.childrengreens.examples.exception.event.TestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * IGNORE 策略订阅者
 * 忽略异常继续处理
 * 适用于可忽略的事件
 */
@Slf4j
@Component
public class IgnoreExceptionSubscriber {

    @DisruptorSubscriber(ring = "ignore-ring", exceptionPolicy = ExceptionPolicy.LOG_AND_CONTINUE)
    public void onEvent(TestEvent event) {
        log.info("[IGNORE] 收到事件: eventId={}, shouldFail={}",
                event.getEventId(), event.isShouldFail());

        if (event.isShouldFail()) {
            throw new RuntimeException("模拟异常: 事件处理失败（将被忽略） - " + event.getEventId());
        }

        log.info("[IGNORE] 事件处理成功: {}", event.getEventId());
    }
}
