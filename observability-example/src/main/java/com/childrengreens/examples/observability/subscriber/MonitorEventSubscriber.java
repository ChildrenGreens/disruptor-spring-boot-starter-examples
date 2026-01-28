package com.childrengreens.examples.observability.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.observability.event.MonitorEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * 监控事件订阅者
 * 演示如何在订阅者中添加自定义指标
 */
@Slf4j
@Component
public class MonitorEventSubscriber {

    private final Counter processedCounter;
    private final Counter errorCounter;
    private final Timer processTimer;
    private final Random random = new Random();

    public MonitorEventSubscriber(MeterRegistry meterRegistry) {
        // 创建自定义指标
        this.processedCounter = Counter.builder("disruptor.custom.processed")
                .tag("ring", "monitor-ring")
                .description("Number of processed events")
                .register(meterRegistry);

        this.errorCounter = Counter.builder("disruptor.custom.errors")
                .tag("ring", "monitor-ring")
                .description("Number of processing errors")
                .register(meterRegistry);

        this.processTimer = Timer.builder("disruptor.custom.process.time")
                .tag("ring", "monitor-ring")
                .description("Event processing time")
                .register(meterRegistry);
    }

    @DisruptorSubscriber(ring = "monitor-ring")
    public void onEvent(MonitorEvent event) {
        // 使用 Timer 记录处理时间
        processTimer.record(() -> {
            try {
                log.debug("[监控] 处理事件: eventId={}, eventType={}",
                        event.getEventId(), event.getEventType());

                // 模拟处理时间
                simulateProcessing();

                // 模拟随机错误
                if (random.nextInt(100) < 5) { // 5% 错误率
                    throw new RuntimeException("模拟处理错误");
                }

                processedCounter.increment();
                log.debug("[监控] 事件处理成功: {}", event.getEventId());

            } catch (Exception e) {
                errorCounter.increment();
                log.warn("[监控] 事件处理失败: {} - {}", event.getEventId(), e.getMessage());
            }
        });
    }

    private void simulateProcessing() {
        try {
            // 模拟 10-50ms 的处理时间
            Thread.sleep(10 + random.nextInt(40));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
