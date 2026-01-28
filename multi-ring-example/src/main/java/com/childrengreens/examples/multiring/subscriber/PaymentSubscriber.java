package com.childrengreens.examples.multiring.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.multiring.event.PaymentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付事件订阅者
 * 订阅 payment-ring 环的事件
 */
@Slf4j
@Component
public class PaymentSubscriber {

    @DisruptorSubscriber(ring = "payment-ring")
    public void onPaymentEvent(PaymentEvent event) {
        log.info("[支付环] 收到支付事件: paymentId={}, orderId={}, amount={}, method={}, status={}",
                event.getPaymentId(),
                event.getOrderId(),
                event.getAmount(),
                event.getPaymentMethod(),
                event.getStatus());

        // 处理支付业务逻辑
        processPayment(event);
    }

    private void processPayment(PaymentEvent event) {
        log.info("[支付环] 处理支付: {} - 订单: {} - 状态: {}",
                event.getPaymentId(),
                event.getOrderId(),
                event.getStatus());
    }
}
