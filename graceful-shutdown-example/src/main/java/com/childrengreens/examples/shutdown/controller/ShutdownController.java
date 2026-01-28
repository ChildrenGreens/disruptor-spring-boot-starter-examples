package com.childrengreens.examples.shutdown.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.shutdown.event.ShutdownTestEvent;
import com.childrengreens.examples.shutdown.subscriber.DrainSubscriber;
import com.childrengreens.examples.shutdown.subscriber.HaltSubscriber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 优雅关闭示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/shutdown")
@RequiredArgsConstructor
public class ShutdownController {

    private final DisruptorTemplate disruptorTemplate;
    private final DrainSubscriber drainSubscriber;
    private final HaltSubscriber haltSubscriber;

    /**
     * 发布事件到 DRAIN 环
     */
    @PostMapping("/drain/publish")
    public String publishToDrain(@RequestParam(defaultValue = "20") int count) {
        log.info("发布 {} 个事件到 DRAIN 环", count);

        for (int i = 0; i < count; i++) {
            ShutdownTestEvent event = new ShutdownTestEvent(
                    "DRAIN-" + UUID.randomUUID().toString().substring(0, 8),
                    i + 1,
                    "DRAIN 测试数据 #" + (i + 1),
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("drain-ring", event);
        }

        return String.format("已发布 %d 个事件到 DRAIN 环。发送 SIGTERM 测试优雅关闭（会等待所有事件处理完成）", count);
    }

    /**
     * 发布事件到 HALT 环
     */
    @PostMapping("/halt/publish")
    public String publishToHalt(@RequestParam(defaultValue = "20") int count) {
        log.info("发布 {} 个事件到 HALT 环", count);

        for (int i = 0; i < count; i++) {
            ShutdownTestEvent event = new ShutdownTestEvent(
                    "HALT-" + UUID.randomUUID().toString().substring(0, 8),
                    i + 1,
                    "HALT 测试数据 #" + (i + 1),
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("halt-ring", event);
        }

        return String.format("已发布 %d 个事件到 HALT 环。发送 SIGTERM 测试快速关闭（立即停止）", count);
    }

    /**
     * 同时发布到两个环
     */
    @PostMapping("/both/publish")
    public String publishToBoth(@RequestParam(defaultValue = "20") int count) {
        log.info("发布 {} 个事件到两个环", count);

        for (int i = 0; i < count; i++) {
            // 发布到 DRAIN 环
            ShutdownTestEvent drainEvent = new ShutdownTestEvent(
                    "DRAIN-" + UUID.randomUUID().toString().substring(0, 8),
                    i + 1,
                    "DRAIN 测试数据 #" + (i + 1),
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("drain-ring", drainEvent);

            // 发布到 HALT 环
            ShutdownTestEvent haltEvent = new ShutdownTestEvent(
                    "HALT-" + UUID.randomUUID().toString().substring(0, 8),
                    i + 1,
                    "HALT 测试数据 #" + (i + 1),
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("halt-ring", haltEvent);
        }

        return String.format("已发布 %d 个事件到两个环。发送 SIGTERM 观察不同关闭策略的行为", count);
    }

    /**
     * 获取处理统计
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("drain-ring-processed", drainSubscriber.getProcessedCount());
        stats.put("halt-ring-processed", haltSubscriber.getProcessedCount());
        return stats;
    }

    /**
     * 返回测试说明
     */
    @GetMapping("/help")
    public String getHelp() {
        return """
                优雅关闭测试说明：

                1. DRAIN 策略测试（等待所有事件处理完成）:
                   POST /shutdown/drain/publish?count=20
                   然后发送 SIGTERM (kill -15 <pid>) 或 Ctrl+C
                   观察：应用会等待所有事件处理完成后才关闭

                2. HALT 策略测试（立即停止）:
                   POST /shutdown/halt/publish?count=20
                   然后发送 SIGTERM
                   观察：应用会立即停止，可能有未处理的事件

                3. 对比测试:
                   POST /shutdown/both/publish?count=20
                   然后发送 SIGTERM
                   观察两个环的不同关闭行为

                4. 查看统计:
                   GET /shutdown/stats

                配置说明（见 application.yml）:
                - drain-ring: shutdown-strategy=DRAIN, shutdown-timeout=30s
                - halt-ring: shutdown-strategy=HALT

                注意：每个事件处理耗时约 500ms
                """;
    }
}
