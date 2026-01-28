package com.childrengreens.examples.observability.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.observability.event.MonitorEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 可观测性示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/observability")
@RequiredArgsConstructor
public class ObservabilityController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 发布事件到监控环
     */
    @PostMapping("/publish")
    public String publishEvent(@RequestParam(defaultValue = "TEST") String eventType) {
        String eventId = "MON-" + UUID.randomUUID().toString().substring(0, 8);

        MonitorEvent event = new MonitorEvent(
                eventId,
                eventType,
                "监控测试数据",
                LocalDateTime.now()
        );

        disruptorTemplate.publish("monitor-ring", event);
        return "事件已发布: " + eventId;
    }

    /**
     * 批量发布事件（用于观察指标变化）
     */
    @PostMapping("/publish/batch")
    public String publishBatch(@RequestParam(defaultValue = "100") int count) {
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            MonitorEvent event = new MonitorEvent(
                    "MON-" + UUID.randomUUID().toString().substring(0, 8),
                    "BATCH-" + (i % 5),
                    "批量测试数据 #" + i,
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("monitor-ring", event);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("批量发布 {} 个事件，耗时: {} ms", count, duration);

        return String.format("已发布 %d 个事件，耗时 %d ms。查看指标: /actuator/prometheus", count, duration);
    }

    /**
     * 发布事件到慢处理环（用于观察积压）
     */
    @PostMapping("/slow/publish")
    public String publishToSlow(@RequestParam(defaultValue = "50") int count) {
        for (int i = 0; i < count; i++) {
            MonitorEvent event = new MonitorEvent(
                    "SLOW-" + UUID.randomUUID().toString().substring(0, 8),
                    "SLOW_TEST",
                    "慢处理测试数据 #" + i,
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("slow-ring", event);
        }

        log.info("发布 {} 个事件到慢处理环", count);
        return String.format("已发布 %d 个事件到慢处理环。观察积压: /actuator/disruptor", count);
    }

    /**
     * 返回可用的监控端点信息
     */
    @GetMapping("/endpoints")
    public String getEndpointsInfo() {
        return """
                可用的监控端点：

                1. Disruptor 状态信息
                   GET /actuator/disruptor

                2. 所有指标列表
                   GET /actuator/metrics

                3. 具体指标详情（示例）
                   GET /actuator/metrics/disruptor.ringbuffer.remainingCapacity
                   GET /actuator/metrics/disruptor.custom.processed
                   GET /actuator/metrics/disruptor.custom.errors
                   GET /actuator/metrics/disruptor.custom.process.time

                4. Prometheus 格式指标
                   GET /actuator/prometheus

                5. 健康检查
                   GET /actuator/health

                测试命令：
                - 批量发布: POST /observability/publish/batch?count=100
                - 慢处理测试: POST /observability/slow/publish?count=50
                """;
    }
}
