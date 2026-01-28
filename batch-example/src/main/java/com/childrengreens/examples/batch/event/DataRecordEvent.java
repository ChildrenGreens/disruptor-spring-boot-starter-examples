package com.childrengreens.examples.batch.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 数据记录事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataRecordEvent {
    private String recordId;
    private String tableName;
    private String operation;  // INSERT, UPDATE, DELETE
    private String data;
    private LocalDateTime createTime;
}
