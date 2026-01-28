package com.childrengreens.examples.exception.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.exception.event.TestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 自定义异常处理器订阅者
 * 使用配置文件中指定的自定义异常处理器
 */
@Slf4j
@Component
public class CustomHandlerSubscriber {

    @DisruptorSubscriber(ring = "custom-ring")
    public void onEvent(TestEvent event) {
        log.info("[CUSTOM] 收到事件: eventId={}, shouldFail={}",
                event.getEventId(), event.isShouldFail());

        if (event.isShouldFail()) {
            throw new RuntimeException("模拟异常: 将由自定义处理器处理 - " + event.getEventId());
        }

        log.info("[CUSTOM] 事件处理成功: {}", event.getEventId());
    }
}
