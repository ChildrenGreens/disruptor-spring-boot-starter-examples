package com.childrengreens.examples.observability.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.observability.event.MonitorEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * 慢处理订阅者
 * 用于演示积压监控
 */
@Slf4j
@Component
public class SlowSubscriber {

    private final Random random = new Random();

    @DisruptorSubscriber(ring = "slow-ring")
    public void onEvent(MonitorEvent event) throws InterruptedException {
        log.debug("[慢处理] 开始处理事件: {}", event.getEventId());

        // 模拟慢处理（100-500ms）
        Thread.sleep(100 + random.nextInt(400));

        log.debug("[慢处理] 完成处理事件: {}", event.getEventId());
    }
}
