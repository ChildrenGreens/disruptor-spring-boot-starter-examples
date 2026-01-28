package com.childrengreens.examples.workmode.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 工作任务事件 - 用于演示竞争消费模式
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkTaskEvent {
    private String taskId;
    private String taskType;
    private String payload;
    private int priority;
    private LocalDateTime createTime;
}
