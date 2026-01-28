package com.childrengreens.examples.multiring.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 通知事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private String notificationId;
    private String userId;
    private String type;  // EMAIL, SMS, PUSH
    private String title;
    private String content;
    private LocalDateTime createTime;
}
