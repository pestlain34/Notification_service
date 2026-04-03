package org.example.notification_service.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.dto.event.NotificationEvent;
import org.example.notification_service.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {
    private final NotificationService notificationService;
    private  final DlqProducer dlqProducer;
    @KafkaListener(topics = "notification.events", groupId = "notification-service-group")
    public void listen(NotificationEvent event){
        try{
            notificationService.processNotification(event);
        }
        catch(Exception e){
            dlqProducer.sendToDlq(event);
            log.error("Failed to process event {} go to DLQ", event.getEventId(), e);
        }
    }
}
