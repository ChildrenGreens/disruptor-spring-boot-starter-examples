package com.childrengreens.examples.workmode.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务事件 - 用于演示广播模式
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskEvent {
    private String taskId;
    private String taskName;
    private String description;
    private LocalDateTime createTime;
}
