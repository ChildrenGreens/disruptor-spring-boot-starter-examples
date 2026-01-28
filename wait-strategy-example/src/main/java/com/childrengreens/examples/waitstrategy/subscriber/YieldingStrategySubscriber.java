package com.childrengreens.examples.waitstrategy.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.waitstrategy.event.PerformanceEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * YIELDING 策略订阅者
 * 使用 Thread.yield() 让出 CPU
 * 高吞吐量场景表现良好
 */
@Slf4j
@Component
public class YieldingStrategySubscriber {

    private final AtomicLong totalLatency = new AtomicLong(0);
    private final AtomicLong eventCount = new AtomicLong(0);

    @DisruptorSubscriber(ring = "yielding-ring")
    public void onEvent(PerformanceEvent event) {
        long receiveTime = System.nanoTime();
        long latency = receiveTime - event.getPublishTime();

        totalLatency.addAndGet(latency);
        long count = eventCount.incrementAndGet();

        if (count % 1000 == 0) {
            double avgLatency = totalLatency.get() / (double) count / 1_000_000.0;
            log.info("[YIELDING] 已处理 {} 个事件，平均延迟: {:.3f} ms", count, avgLatency);
        }
    }

    public void resetStats() {
        totalLatency.set(0);
        eventCount.set(0);
    }

    public double getAverageLatencyMs() {
        long count = eventCount.get();
        if (count == 0) return 0;
        return totalLatency.get() / (double) count / 1_000_000.0;
    }

    public long getEventCount() {
        return eventCount.get();
    }
}
