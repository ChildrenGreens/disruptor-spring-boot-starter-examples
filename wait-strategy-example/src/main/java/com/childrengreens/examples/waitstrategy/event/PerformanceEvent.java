package com.childrengreens.examples.waitstrategy.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 性能测试事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceEvent {
    private String eventId;
    private String ringName;
    private long publishTime;  // 发布时间戳（纳秒）
    private String payload;
    private LocalDateTime createTime;
}
