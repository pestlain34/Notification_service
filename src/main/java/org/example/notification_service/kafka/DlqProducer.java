package org.example.notification_service.kafka;

import lombok.RequiredArgsConstructor;
import org.example.notification_service.dto.event.NotificationEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DlqProducer {
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    public void sendToDlq(NotificationEvent event){
        kafkaTemplate.send("notification.dlq", event.getEventId(), event);
    }
}
