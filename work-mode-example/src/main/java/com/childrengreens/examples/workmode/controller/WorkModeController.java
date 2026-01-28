package com.childrengreens.examples.workmode.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.workmode.event.TaskEvent;
import com.childrengreens.examples.workmode.event.WorkTaskEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 工作模式示例控制器
 */
@Slf4j
@RestController
@RequestMapping("/work-mode")
@RequiredArgsConstructor
public class WorkModeController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 发布广播事件
     * 所有订阅者（日志、监控、审计）都会收到并处理
     */
    @PostMapping("/broadcast")
    public String publishBroadcast(@RequestParam String taskName,
                                   @RequestParam(required = false) String description) {
        String taskId = "TASK-" + UUID.randomUUID().toString().substring(0, 8);

        TaskEvent event = new TaskEvent(
                taskId,
                taskName,
                description != null ? description : "默认描述",
                LocalDateTime.now()
        );

        disruptorTemplate.publish("broadcast-ring", event);
        log.info("发布广播事件: taskId={}", taskId);
        return "广播事件已发布: " + taskId + " (将被所有订阅者处理)";
    }

    /**
     * 发布工作任务事件
     * 只有一个工作者会处理该事件
     */
    @PostMapping("/worker")
    public String publishWorkerTask(@RequestParam String taskType,
                                    @RequestParam(required = false) String payload,
                                    @RequestParam(defaultValue = "1") int priority) {
        String taskId = "WORK-" + UUID.randomUUID().toString().substring(0, 8);

        WorkTaskEvent event = new WorkTaskEvent(
                taskId,
                taskType,
                payload != null ? payload : "{}",
                priority,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("worker-ring", event);
        log.info("发布工作任务: taskId={}", taskId);
        return "工作任务已发布: " + taskId + " (将被其中一个工作者处理)";
    }

    /**
     * 批量发布工作任务（演示负载均衡效果）
     */
    @PostMapping("/worker/batch")
    public String publishBatchWorkerTasks(@RequestParam(defaultValue = "10") int count) {
        for (int i = 0; i < count; i++) {
            String taskId = "WORK-" + UUID.randomUUID().toString().substring(0, 8);
            WorkTaskEvent event = new WorkTaskEvent(
                    taskId,
                    "TYPE-" + (i % 3),
                    "{\"index\": " + i + "}",
                    i % 5,
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("worker-ring", event);
        }

        log.info("批量发布工作任务: count={}", count);
        return "已批量发布 " + count + " 个工作任务（将被3个工作者竞争处理）";
    }
}
