package com.childrengreens.examples.multiring.subscriber;

import com.childrengreens.disruptor.annotation.DisruptorSubscriber;
import com.childrengreens.examples.multiring.event.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 通知事件订阅者
 * 订阅 notification-ring 环的事件
 */
@Slf4j
@Component
public class NotificationSubscriber {

    @DisruptorSubscriber(ring = "notification-ring")
    public void onNotificationEvent(NotificationEvent event) {
        log.info("[通知环] 收到通知事件: notificationId={}, userId={}, type={}, title={}",
                event.getNotificationId(),
                event.getUserId(),
                event.getType(),
                event.getTitle());

        // 根据类型发送不同的通知
        sendNotification(event);
    }

    private void sendNotification(NotificationEvent event) {
        switch (event.getType()) {
            case "EMAIL":
                log.info("[通知环] 发送邮件给用户 {}: {}", event.getUserId(), event.getTitle());
                break;
            case "SMS":
                log.info("[通知环] 发送短信给用户 {}: {}", event.getUserId(), event.getTitle());
                break;
            case "PUSH":
                log.info("[通知环] 发送推送给用户 {}: {}", event.getUserId(), event.getTitle());
                break;
            default:
                log.warn("[通知环] 未知的通知类型: {}", event.getType());
        }
    }
}
