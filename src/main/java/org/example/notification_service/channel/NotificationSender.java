package org.example.notification_service.channel;

import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;

public interface NotificationSender {
    NotificationChannel supports();

    void send(Notification event);
}
