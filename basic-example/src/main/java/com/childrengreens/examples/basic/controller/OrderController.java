package com.childrengreens.examples.basic.controller;

import com.childrengreens.disruptor.core.DisruptorTemplate;
import com.childrengreens.examples.basic.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单控制器
 * 演示如何使用 DisruptorTemplate 发布事件
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final DisruptorTemplate disruptorTemplate;

    /**
     * 创建订单并发布事件
     */
    @PostMapping
    public String createOrder(@RequestParam String productName,
                              @RequestParam BigDecimal amount) {
        String orderId = UUID.randomUUID().toString();
        String userId = "user-" + System.currentTimeMillis();

        OrderCreatedEvent event = new OrderCreatedEvent(
                orderId,
                userId,
                productName,
                amount,
                LocalDateTime.now()
        );

        // 发布事件到默认的 RingBuffer
        disruptorTemplate.publish("default", event);

        log.info("订单创建成功，已发布事件: orderId={}", orderId);
        return "订单创建成功: " + orderId;
    }

    /**
     * 批量创建订单（测试用）
     */
    @PostMapping("/batch")
    public String createBatchOrders(@RequestParam(defaultValue = "10") int count) {
        for (int i = 0; i < count; i++) {
            OrderCreatedEvent event = new OrderCreatedEvent(
                    UUID.randomUUID().toString(),
                    "user-" + i,
                    "商品-" + i,
                    BigDecimal.valueOf(100 + i),
                    LocalDateTime.now()
            );
            disruptorTemplate.publish("default", event);
        }

        log.info("批量创建订单成功，共发布 {} 个事件", count);
        return "批量创建订单成功: " + count + " 个";
    }
}
