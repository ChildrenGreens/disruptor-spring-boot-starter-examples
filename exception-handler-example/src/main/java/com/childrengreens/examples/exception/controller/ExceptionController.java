package com.childrengreens.examples.exception.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.exception.event.TestEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 异常处理示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/exception")
@RequiredArgsConstructor
public class ExceptionController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 测试 LOG_AND_CONTINUE 策略
     */
    @PostMapping("/log-continue")
    public String testLogAndContinue(@RequestParam(defaultValue = "false") boolean shouldFail) {
        String eventId = "LC-" + UUID.randomUUID().toString().substring(0, 8);

        TestEvent event = new TestEvent(
                eventId,
                "LOG_AND_CONTINUE_TEST",
                "测试数据",
                shouldFail,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("log-continue-ring", event);
        return "LOG_AND_CONTINUE 测试事件已发布: " + eventId + " (shouldFail=" + shouldFail + ")";
    }

    /**
     * 测试 LOG_AND_HALT 策略
     */
    @PostMapping("/log-halt")
    public String testLogAndHalt(@RequestParam(defaultValue = "false") boolean shouldFail) {
        String eventId = "LH-" + UUID.randomUUID().toString().substring(0, 8);

        TestEvent event = new TestEvent(
                eventId,
                "LOG_AND_HALT_TEST",
                "测试数据",
                shouldFail,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("log-halt-ring", event);
        return "LOG_AND_HALT 测试事件已发布: " + eventId + " (shouldFail=" + shouldFail + ")";
    }

    /**
     * 测试 IGNORE 策略
     */
    @PostMapping("/ignore")
    public String testIgnore(@RequestParam(defaultValue = "false") boolean shouldFail) {
        String eventId = "IG-" + UUID.randomUUID().toString().substring(0, 8);

        TestEvent event = new TestEvent(
                eventId,
                "IGNORE_TEST",
                "测试数据",
                shouldFail,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("ignore-ring", event);
        return "IGNORE 测试事件已发布: " + eventId + " (shouldFail=" + shouldFail + ")";
    }

    /**
     * 测试自定义异常处理器
     */
    @PostMapping("/custom")
    public String testCustomHandler(@RequestParam(defaultValue = "false") boolean shouldFail) {
        String eventId = "CU-" + UUID.randomUUID().toString().substring(0, 8);

        TestEvent event = new TestEvent(
                eventId,
                "CUSTOM_TEST",
                "测试数据",
                shouldFail,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("custom-ring", event);
        return "CUSTOM 测试事件已发布: " + eventId + " (shouldFail=" + shouldFail + ")";
    }

    /**
     * 批量测试（混合成功和失败的事件）
     */
    @PostMapping("/batch-test")
    public String batchTest(@RequestParam String ring,
                            @RequestParam(defaultValue = "10") int count,
                            @RequestParam(defaultValue = "3") int failCount) {
        for (int i = 0; i < count; i++) {
            String eventId = ring.toUpperCase().substring(0, 2) + "-" +
                    UUID.randomUUID().toString().substring(0, 8);
            boolean shouldFail = i < failCount;  // 前 failCount 个事件会失败

            TestEvent event = new TestEvent(
                    eventId,
                    "BATCH_TEST",
                    "测试数据 #" + i,
                    shouldFail,
                    LocalDateTime.now()
            );

            disruptorTemplate.publish(ring, event);
        }

        return "已发布 " + count + " 个事件到 " + ring + "，其中 " + failCount + " 个会触发异常";
    }
}
