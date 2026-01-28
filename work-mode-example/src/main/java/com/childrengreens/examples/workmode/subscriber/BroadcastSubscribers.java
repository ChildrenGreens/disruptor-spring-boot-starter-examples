package com.childrengreens.examples.workmode.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.workmode.event.TaskEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 广播模式订阅者
 * MODE_HANDLER 模式下，每个订阅者都会收到所有事件
 *
 * 本示例中有3个订阅者：
 * - 日志订阅者：记录任务日志
 * - 监控订阅者：监控任务状态
 * - 审计订阅者：审计任务操作
 *
 * 当发布一个事件时，这3个订阅者都会收到并处理
 */
@Slf4j
@Component
public class BroadcastSubscribers {

    /**
     * 日志订阅者 - 记录任务日志
     */
    @DisruptorSubscriber(ring = "broadcast-ring", order = 1)
    public void logSubscriber(TaskEvent event) {
        log.info("[广播-日志] 收到任务: taskId={}, taskName={}, description={}",
                event.getTaskId(),
                event.getTaskName(),
                event.getDescription());
    }

    /**
     * 监控订阅者 - 监控任务状态
     */
    @DisruptorSubscriber(ring = "broadcast-ring", order = 2)
    public void monitorSubscriber(TaskEvent event) {
        log.info("[广播-监控] 监控任务: taskId={}, 创建时间={}",
                event.getTaskId(),
                event.getCreateTime());
    }

    /**
     * 审计订阅者 - 审计任务操作
     */
    @DisruptorSubscriber(ring = "broadcast-ring", order = 3)
    public void auditSubscriber(TaskEvent event) {
        log.info("[广播-审计] 审计任务: taskId={}, taskName={}",
                event.getTaskId(),
                event.getTaskName());
    }
}
