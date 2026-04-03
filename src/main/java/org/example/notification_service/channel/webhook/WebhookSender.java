package org.example.notification_service.channel.webhook;

import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;

@Slf4j
public class WebhookSender implements NotificationSender {
    @Override
    public NotificationChannel supports(){
        return NotificationChannel.WEBHOOK;
    }
    @Override
    public void send(Notification event){
        log.info("Webhook notification sent");
    }
}
