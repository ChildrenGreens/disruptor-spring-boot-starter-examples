package com.childrengreens.examples.multiring.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.multiring.event.NotificationEvent;
import com.childrengreens.examples.multiring.event.OrderEvent;
import com.childrengreens.examples.multiring.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 多环示例控制器
 * 演示如何向不同的 RingBuffer 发布事件
 */
@Slf4j
@RestController
@RequestMapping("/multi-ring")
@RequiredArgsConstructor
public class MultiRingController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 发布订单事件到 order-ring
     */
    @PostMapping("/order")
    public String publishOrderEvent(@RequestParam BigDecimal amount) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        String userId = "USER-" + System.currentTimeMillis() % 1000;

        OrderEvent event = new OrderEvent(
                orderId,
                userId,
                amount,
                "CREATED",
                LocalDateTime.now()
        );

        disruptorTemplate.publish("order-ring", event);
        log.info("发布订单事件到 order-ring: {}", orderId);
        return "订单事件已发布: " + orderId;
    }

    /**
     * 发布支付事件到 payment-ring
     */
    @PostMapping("/payment")
    public String publishPaymentEvent(@RequestParam String orderId,
                                      @RequestParam BigDecimal amount,
                                      @RequestParam(defaultValue = "ALIPAY") String method) {
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);

        PaymentEvent event = new PaymentEvent(
                paymentId,
                orderId,
                amount,
                method,
                "SUCCESS",
                LocalDateTime.now()
        );

        disruptorTemplate.publish("payment-ring", event);
        log.info("发布支付事件到 payment-ring: {}", paymentId);
        return "支付事件已发布: " + paymentId;
    }

    /**
     * 发布通知事件到 notification-ring
     */
    @PostMapping("/notification")
    public String publishNotificationEvent(@RequestParam String userId,
                                           @RequestParam(defaultValue = "EMAIL") String type,
                                           @RequestParam String title,
                                           @RequestParam String content) {
        String notificationId = "NTF-" + UUID.randomUUID().toString().substring(0, 8);

        NotificationEvent event = new NotificationEvent(
                notificationId,
                userId,
                type,
                title,
                content,
                LocalDateTime.now()
        );

        disruptorTemplate.publish("notification-ring", event);
        log.info("发布通知事件到 notification-ring: {}", notificationId);
        return "通知事件已发布: " + notificationId;
    }

    /**
     * 模拟完整的业务流程：创建订单 -> 支付 -> 发送通知
     */
    @PostMapping("/full-process")
    public String fullProcess(@RequestParam String productName,
                              @RequestParam BigDecimal amount) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        String userId = "USER-" + System.currentTimeMillis() % 1000;

        // 1. 发布订单事件
        OrderEvent orderEvent = new OrderEvent(orderId, userId, amount, "CREATED", LocalDateTime.now());
        disruptorTemplate.publish("order-ring", orderEvent);

        // 2. 发布支付事件
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        PaymentEvent paymentEvent = new PaymentEvent(paymentId, orderId, amount, "WECHAT", "SUCCESS", LocalDateTime.now());
        disruptorTemplate.publish("payment-ring", paymentEvent);

        // 3. 发布通知事件
        String notificationId = "NTF-" + UUID.randomUUID().toString().substring(0, 8);
        NotificationEvent notificationEvent = new NotificationEvent(
                notificationId, userId, "EMAIL",
                "订单支付成功",
                "您的订单 " + orderId + " 已支付成功，金额: " + amount,
                LocalDateTime.now()
        );
        disruptorTemplate.publish("notification-ring", notificationEvent);

        log.info("完整业务流程已执行: orderId={}, paymentId={}, notificationId={}", orderId, paymentId, notificationId);
        return "完整流程已执行 - 订单: " + orderId + ", 支付: " + paymentId + ", 通知: " + notificationId;
    }
}
