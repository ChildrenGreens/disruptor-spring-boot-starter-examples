package com.childrengreens.examples.shutdown.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 关闭测试事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShutdownTestEvent {
    private String eventId;
    private int sequenceNumber;
    private String payload;
    private LocalDateTime createTime;
}
