package com.childrengreens.examples.batch.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.batch.event.DataRecordEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据记录批处理订阅者
 * 演示如何对批量数据进行分组处理
 */
@Slf4j
@Component
public class DataRecordBatchSubscriber {

    /**
     * 批量处理数据记录事件
     * 按表名分组后批量处理
     *
     * @param events 数据记录事件列表
     */
    @DisruptorSubscriber(ring = "data-ring", batch = true)
    public void onDataRecordBatch(List<DataRecordEvent> events) {
        log.info("[数据批处理] 收到 {} 条数据记录事件", events.size());

        // 按表名分组
        Map<String, List<DataRecordEvent>> groupedByTable = events.stream()
                .collect(Collectors.groupingBy(DataRecordEvent::getTableName));

        // 按表分批处理
        groupedByTable.forEach((tableName, tableEvents) -> {
            log.info("[数据批处理] 处理表 {} 的 {} 条记录", tableName, tableEvents.size());

            // 按操作类型再分组
            Map<String, List<DataRecordEvent>> groupedByOperation = tableEvents.stream()
                    .collect(Collectors.groupingBy(DataRecordEvent::getOperation));

            groupedByOperation.forEach((operation, opEvents) -> {
                log.info("[数据批处理] 表 {} - 操作 {} - {} 条记录",
                        tableName, operation, opEvents.size());

                // 实际应用中可以执行批量 SQL
                switch (operation) {
                    case "INSERT":
                        batchInsert(tableName, opEvents);
                        break;
                    case "UPDATE":
                        batchUpdate(tableName, opEvents);
                        break;
                    case "DELETE":
                        batchDelete(tableName, opEvents);
                        break;
                }
            });
        });

        log.info("[数据批处理] 完成所有数据记录的批量处理");
    }

    private void batchInsert(String tableName, List<DataRecordEvent> events) {
        log.info("[数据批处理] 批量插入 {} 条记录到表 {}", events.size(), tableName);
        // INSERT INTO tableName VALUES (...), (...), (...)
    }

    private void batchUpdate(String tableName, List<DataRecordEvent> events) {
        log.info("[数据批处理] 批量更新 {} 条记录到表 {}", events.size(), tableName);
        // 使用 CASE WHEN 或批量 UPDATE
    }

    private void batchDelete(String tableName, List<DataRecordEvent> events) {
        log.info("[数据批处理] 批量删除 {} 条记录从表 {}", events.size(), tableName);
        // DELETE FROM tableName WHERE id IN (...)
    }
}
