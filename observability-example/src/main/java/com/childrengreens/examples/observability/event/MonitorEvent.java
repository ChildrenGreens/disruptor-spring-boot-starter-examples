package com.childrengreens.examples.observability.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 监控测试事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonitorEvent {
    private String eventId;
    private String eventType;
    private String payload;
    private LocalDateTime createTime;
}
