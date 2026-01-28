package com.childrengreens.examples.batch.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.batch.event.DataRecordEvent;
import com.childrengreens.examples.batch.event.LogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 批处理示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/batch")
@RequiredArgsConstructor
public class BatchController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 发布日志事件（批处理）
     */
    @PostMapping("/log")
    public String publishLogEvent(@RequestParam String level,
                                  @RequestParam String message,
                                  @RequestParam(defaultValue = "system") String source) {
        String logId = "LOG-" + UUID.randomUUID().toString().substring(0, 8);

        LogEvent event = new LogEvent(
                logId,
                level.toUpperCase(),
                message,
                source,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("log-ring", event);
        return "日志事件已发布: " + logId;
    }

    /**
     * 批量发布日志事件（演示批处理效果）
     */
    @PostMapping("/log/batch")
    public String publishBatchLogEvents(@RequestParam(defaultValue = "100") int count) {
        String[] levels = {"INFO", "WARN", "ERROR", "DEBUG"};
        String[] sources = {"UserService", "OrderService", "PaymentService", "NotificationService"};

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            String logId = "LOG-" + UUID.randomUUID().toString().substring(0, 8);
            LogEvent event = new LogEvent(
                    logId,
                    levels[i % levels.length],
                    "日志消息 #" + i,
                    sources[i % sources.length],
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("log-ring", event);
        }

        long endTime = System.currentTimeMillis();
        log.info("批量发布 {} 条日志事件，耗时: {} ms", count, endTime - startTime);
        return "已批量发布 " + count + " 条日志事件（将被批量处理）";
    }

    /**
     * 发布数据记录事件（批处理）
     */
    @PostMapping("/data")
    public String publishDataRecordEvent(@RequestParam String tableName,
                                         @RequestParam String operation,
                                         @RequestParam String data) {
        String recordId = "REC-" + UUID.randomUUID().toString().substring(0, 8);

        DataRecordEvent event = new DataRecordEvent(
                recordId,
                tableName,
                operation.toUpperCase(),
                data,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("data-ring", event);
        return "数据记录事件已发布: " + recordId;
    }

    /**
     * 批量发布数据记录事件
     */
    @PostMapping("/data/batch")
    public String publishBatchDataRecordEvents(@RequestParam(defaultValue = "50") int count) {
        String[] tables = {"user", "order", "product", "inventory"};
        String[] operations = {"INSERT", "UPDATE", "DELETE"};

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            String recordId = "REC-" + UUID.randomUUID().toString().substring(0, 8);
            DataRecordEvent event = new DataRecordEvent(
                    recordId,
                    tables[i % tables.length],
                    operations[i % operations.length],
                    "{\"id\": " + i + ", \"value\": \"data-" + i + "\"}",
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("data-ring", event);
        }

        long endTime = System.currentTimeMillis();
        log.info("批量发布 {} 条数据记录事件，耗时: {} ms", count, endTime - startTime);
        return "已批量发布 " + count + " 条数据记录事件（将按表分组批量处理）";
    }

    /**
     * 发布日志事件到单条处理环（对比用）
     */
    @PostMapping("/single/batch")
    public String publishSingleLogEvents(@RequestParam(defaultValue = "100") int count) {
        String[] levels = {"INFO", "WARN", "ERROR", "DEBUG"};

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            String logId = "LOG-" + UUID.randomUUID().toString().substring(0, 8);
            LogEvent event = new LogEvent(
                    logId,
                    levels[i % levels.length],
                    "单条处理日志消息 #" + i,
                    "SingleService",
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("single-ring", event);
        }

        long endTime = System.currentTimeMillis();
        log.info("批量发布 {} 条日志事件到单条处理环，耗时: {} ms", count, endTime - startTime);
        return "已发布 " + count + " 条日志事件到单条处理环（将逐条处理，对比批处理效果）";
    }
}
