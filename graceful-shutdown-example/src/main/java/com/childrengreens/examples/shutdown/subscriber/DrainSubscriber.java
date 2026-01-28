package com.childrengreens.examples.shutdown.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.shutdown.event.ShutdownTestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DRAIN 策略订阅者
 * 关闭时会等待所有事件处理完成
 */
@Slf4j
@Component
public class DrainSubscriber {

    private final AtomicInteger processedCount = new AtomicInteger(0);
    private volatile boolean shuttingDown = false;

    @DisruptorSubscriber(ring = "drain-ring")
    public void onEvent(ShutdownTestEvent event) throws InterruptedException {
        int count = processedCount.incrementAndGet();

        log.info("[DRAIN] 处理事件 #{}: eventId={}, seq={}",
                count, event.getEventId(), event.getSequenceNumber());

        // 模拟耗时处理
        Thread.sleep(500);

        if (shuttingDown) {
            log.info("[DRAIN] 关闭过程中处理事件: #{}", event.getSequenceNumber());
        }

        log.info("[DRAIN] 事件处理完成 #{}: eventId={}", count, event.getEventId());
    }

    @PreDestroy
    public void onShutdown() {
        shuttingDown = true;
        log.info("[DRAIN] 开始关闭，已处理事件数: {}", processedCount.get());
    }

    public int getProcessedCount() {
        return processedCount.get();
    }
}
