package com.childrengreens.examples.exception.handler;

import com.lmax.disruptor.ExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 自定义异常处理器
 * 实现 ExceptionHandler 接口，提供自定义的异常处理逻辑
 */
@Slf4j
@Component("customExceptionHandler")
public class CustomExceptionHandler implements ExceptionHandler<Object> {

    private int exceptionCount = 0;
    private static final int MAX_EXCEPTIONS = 5;

    @Override
    public void handleEventException(Throwable ex, long sequence, Object event) {
        exceptionCount++;
        log.error("[自定义异常处理器] 事件处理异常 - 序号: {}, 事件: {}, 异常次数: {}/{}",
                sequence, event, exceptionCount, MAX_EXCEPTIONS, ex);

        // 自定义逻辑：记录到监控系统
        sendToMonitoringSystem(ex, event);

        // 自定义逻辑：发送告警
        if (exceptionCount >= MAX_EXCEPTIONS) {
            sendAlert("异常次数达到阈值: " + exceptionCount);
            exceptionCount = 0; // 重置计数
        }

        // 自定义逻辑：将失败事件发送到死信队列
        sendToDeadLetterQueue(event, ex);
    }

    @Override
    public void handleOnStartException(Throwable ex) {
        log.error("[自定义异常处理器] 启动异常", ex);
    }

    @Override
    public void handleOnShutdownException(Throwable ex) {
        log.error("[自定义异常处理器] 关闭异常", ex);
    }

    private void sendToMonitoringSystem(Throwable ex, Object event) {
        log.info("[自定义异常处理器] 发送到监控系统: event={}, exception={}",
                event, ex.getMessage());
    }

    private void sendAlert(String message) {
        log.warn("[自定义异常处理器] 发送告警: {}", message);
    }

    private void sendToDeadLetterQueue(Object event, Throwable ex) {
        log.info("[自定义异常处理器] 发送到死信队列: event={}", event);
    }
}
