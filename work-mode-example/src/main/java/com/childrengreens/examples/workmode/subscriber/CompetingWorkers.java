package com.childrengreens.examples.workmode.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.disruptor.annotation.Concurrency;
import com.childrengreens.examples.workmode.event.WorkTaskEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 竞争消费模式订阅者
 * MODE_WORKER 模式下，多个工作者竞争消费事件，每个事件只被一个工作者处理
 *
 * 本示例中有3个工作者：
 * - Worker-1
 * - Worker-2
 * - Worker-3
 *
 * 当发布一个事件时，只有其中一个工作者会处理该事件
 * 这种模式适用于任务分发、负载均衡等场景
 */
@Slf4j
@Component
public class CompetingWorkers {

    /**
     * 工作者1
     */
    @DisruptorSubscriber(ring = "worker-ring", mode = Concurrency.MODE_WORKER)
    public void worker1(WorkTaskEvent event) throws InterruptedException {
        log.info("[Worker-1] 开始处理任务: taskId={}, taskType={}, priority={}",
                event.getTaskId(),
                event.getTaskType(),
                event.getPriority());

        // 模拟任务处理
        Thread.sleep(100);

        log.info("[Worker-1] 完成处理任务: taskId={}", event.getTaskId());
    }

    /**
     * 工作者2
     */
    @DisruptorSubscriber(ring = "worker-ring", mode = Concurrency.MODE_WORKER)
    public void worker2(WorkTaskEvent event) throws InterruptedException {
        log.info("[Worker-2] 开始处理任务: taskId={}, taskType={}, priority={}",
                event.getTaskId(),
                event.getTaskType(),
                event.getPriority());

        // 模拟任务处理
        Thread.sleep(100);

        log.info("[Worker-2] 完成处理任务: taskId={}", event.getTaskId());
    }

    /**
     * 工作者3
     */
    @DisruptorSubscriber(ring = "worker-ring", mode = Concurrency.MODE_WORKER)
    public void worker3(WorkTaskEvent event) throws InterruptedException {
        log.info("[Worker-3] 开始处理任务: taskId={}, taskType={}, priority={}",
                event.getTaskId(),
                event.getTaskType(),
                event.getPriority());

        // 模拟任务处理
        Thread.sleep(100);

        log.info("[Worker-3] 完成处理任务: taskId={}", event.getTaskId());
    }
}
