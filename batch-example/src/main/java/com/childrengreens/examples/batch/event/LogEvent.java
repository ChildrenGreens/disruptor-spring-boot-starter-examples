package com.childrengreens.examples.batch.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 日志事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEvent {
    private String logId;
    private String level;  // INFO, WARN, ERROR
    private String message;
    private String source;
    private LocalDateTime timestamp;
}
