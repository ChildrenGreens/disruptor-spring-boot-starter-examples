package com.childrengreens.examples.waitstrategy.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.waitstrategy.event.PerformanceEvent;
import com.childrengreens.examples.waitstrategy.subscriber.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 等待策略示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/wait-strategy")
@RequiredArgsConstructor
public class WaitStrategyController {

    private final DisruptorTemplate disruptorTemplate;
    private final BlockingStrategySubscriber blockingSubscriber;
    private final YieldingStrategySubscriber yieldingSubscriber;
    private final BusySpinStrategySubscriber busySpinSubscriber;
    private final SleepingStrategySubscriber sleepingSubscriber;

    /**
     * 测试指定策略
     */
    @PostMapping("/test/{strategy}")
    public String testStrategy(@PathVariable String strategy,
                               @RequestParam(defaultValue = "1000") int count) {
        String ringName = strategy.toLowerCase() + "-ring";

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            String eventId = strategy.toUpperCase().substring(0, 2) + "-" +
                    UUID.randomUUID().toString().substring(0, 8);

            PerformanceEvent event = new PerformanceEvent(
                    eventId,
                    ringName,
                    System.nanoTime(),
                    "测试数据 #" + i,
                    LocalDateTime.now()
            );

            disruptorTemplate.publish(ringName, event);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        double throughput = count / (duration / 1000.0);

        log.info("[{}] 发布 {} 个事件，耗时: {} ms，吞吐量: {:.2f} events/sec",
                strategy.toUpperCase(), count, duration, throughput);

        return String.format("%s 策略测试完成: 发布 %d 个事件，耗时 %d ms，吞吐量 %.2f events/sec",
                strategy.toUpperCase(), count, duration, throughput);
    }

    /**
     * 对比测试所有策略
     */
    @PostMapping("/compare")
    public Map<String, Object> compareStrategies(@RequestParam(defaultValue = "10000") int count) {
        Map<String, Object> results = new HashMap<>();

        // 重置所有统计
        blockingSubscriber.resetStats();
        yieldingSubscriber.resetStats();
        busySpinSubscriber.resetStats();
        sleepingSubscriber.resetStats();

        String[] strategies = {"blocking", "yielding", "busyspin", "sleeping"};

        for (String strategy : strategies) {
            String ringName = strategy + "-ring";
            long startTime = System.currentTimeMillis();

            for (int i = 0; i < count; i++) {
                PerformanceEvent event = new PerformanceEvent(
                        UUID.randomUUID().toString().substring(0, 8),
                        ringName,
                        System.nanoTime(),
                        "测试数据",
                        LocalDateTime.now()
                );
                disruptorTemplate.publish(ringName, event);
            }

            long duration = System.currentTimeMillis() - startTime;
            double throughput = count / (duration / 1000.0);

            Map<String, Object> strategyResult = new HashMap<>();
            strategyResult.put("publishDurationMs", duration);
            strategyResult.put("publishThroughput", String.format("%.2f events/sec", throughput));

            results.put(strategy.toUpperCase(), strategyResult);
        }

        // 等待一段时间让所有事件处理完成
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 收集延迟统计
        ((Map<String, Object>) results.get("BLOCKING")).put("avgLatencyMs",
                String.format("%.3f", blockingSubscriber.getAverageLatencyMs()));
        ((Map<String, Object>) results.get("BLOCKING")).put("processedCount",
                blockingSubscriber.getEventCount());

        ((Map<String, Object>) results.get("YIELDING")).put("avgLatencyMs",
                String.format("%.3f", yieldingSubscriber.getAverageLatencyMs()));
        ((Map<String, Object>) results.get("YIELDING")).put("processedCount",
                yieldingSubscriber.getEventCount());

        ((Map<String, Object>) results.get("BUSYSPIN")).put("avgLatencyMs",
                String.format("%.3f", busySpinSubscriber.getAverageLatencyMs()));
        ((Map<String, Object>) results.get("BUSYSPIN")).put("processedCount",
                busySpinSubscriber.getEventCount());

        ((Map<String, Object>) results.get("SLEEPING")).put("avgLatencyMs",
                String.format("%.3f", sleepingSubscriber.getAverageLatencyMs()));
        ((Map<String, Object>) results.get("SLEEPING")).put("processedCount",
                sleepingSubscriber.getEventCount());

        results.put("testConfig", Map.of("eventCount", count));

        return results;
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("BLOCKING", Map.of(
                "eventCount", blockingSubscriber.getEventCount(),
                "avgLatencyMs", String.format("%.3f", blockingSubscriber.getAverageLatencyMs())
        ));

        stats.put("YIELDING", Map.of(
                "eventCount", yieldingSubscriber.getEventCount(),
                "avgLatencyMs", String.format("%.3f", yieldingSubscriber.getAverageLatencyMs())
        ));

        stats.put("BUSYSPIN", Map.of(
                "eventCount", busySpinSubscriber.getEventCount(),
                "avgLatencyMs", String.format("%.3f", busySpinSubscriber.getAverageLatencyMs())
        ));

        stats.put("SLEEPING", Map.of(
                "eventCount", sleepingSubscriber.getEventCount(),
                "avgLatencyMs", String.format("%.3f", sleepingSubscriber.getAverageLatencyMs())
        ));

        return stats;
    }

    /**
     * 重置统计
     */
    @PostMapping("/reset")
    public String resetStats() {
        blockingSubscriber.resetStats();
        yieldingSubscriber.resetStats();
        busySpinSubscriber.resetStats();
        sleepingSubscriber.resetStats();
        return "统计信息已重置";
    }
}
