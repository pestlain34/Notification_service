package org.example.notification_service.channel.push;

import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;

@Slf4j
public class PushSender implements NotificationSender {
    @Override
    public NotificationChannel supports(){
        return NotificationChannel.PUSH;
    }
    @Override
    public void send(Notification event){
        log.info("Push notification sent");
    }
}
