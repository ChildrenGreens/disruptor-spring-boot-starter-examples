package com.childrengreens.examples.multiring.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.multiring.event.OrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单事件订阅者
 * 订阅 order-ring 环的事件
 */
@Slf4j
@Component
public class OrderSubscriber {

    @DisruptorSubscriber(ring = "order-ring")
    public void onOrderEvent(OrderEvent event) {
        log.info("[订单环] 收到订单事件: orderId={}, userId={}, amount={}, status={}",
                event.getOrderId(),
                event.getUserId(),
                event.getAmount(),
                event.getStatus());

        // 处理订单业务逻辑
        processOrder(event);
    }

    private void processOrder(OrderEvent event) {
        log.info("[订单环] 处理订单: {} - 状态: {}", event.getOrderId(), event.getStatus());
    }
}
