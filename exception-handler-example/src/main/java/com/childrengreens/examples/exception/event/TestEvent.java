package com.childrengreens.examples.exception.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 测试事件 - 用于演示异常处理
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestEvent {
    private String eventId;
    private String eventType;
    private String payload;
    private boolean shouldFail;  // 是否应该触发异常
    private LocalDateTime createTime;
}
