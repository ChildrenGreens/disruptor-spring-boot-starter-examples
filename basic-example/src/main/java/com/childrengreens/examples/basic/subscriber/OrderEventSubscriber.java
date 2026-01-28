package com.childrengreens.examples.basic.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.basic.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单事件订阅者
 * 演示如何使用 @DisruptorSubscriber 注解订阅事件
 */
@Slf4j
@Component
public class OrderEventSubscriber {

    /**
     * 处理订单创建事件
     *
     * @param event 订单创建事件
     */
    @DisruptorSubscriber(ring = "default")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("收到订单创建事件: orderId={}, userId={}, productName={}, amount={}",
                event.getOrderId(),
                event.getUserId(),
                event.getProductName(),
                event.getAmount());

        // 模拟业务处理
        processOrder(event);
    }

    private void processOrder(OrderCreatedEvent event) {
        log.info("处理订单: {} - 开始处理...", event.getOrderId());
        // 实际业务逻辑：保存订单、发送通知等
        log.info("处理订单: {} - 处理完成", event.getOrderId());
    }
}
