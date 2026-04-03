package org.example.notification_service.mapper;

import lombok.RequiredArgsConstructor;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.dto.response.NotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationResponse toResponse(Notification entity){
        if(entity == null) return null;
        return NotificationResponse.builder()
                .id(entity.getId())
                .eventId(entity.getEventId())
                .channel(entity.getChannel())
                .recipient(entity.getRecipient())
                .subject(entity.getSubject())
                .body(entity.getBody())
                .priority(entity.getPriority())
                .status(entity.getStatus())
                .retryCount(entity.getRetryCount())
                .maxRetries(entity.getMaxRetries())
                .nextRetryAt(entity.getNextRetryAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
