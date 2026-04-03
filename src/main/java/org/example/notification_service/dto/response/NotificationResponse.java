package org.example.notification_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.notification_service.domain.model.NotificationChannel;
import org.example.notification_service.domain.model.NotificationPriority;
import org.example.notification_service.domain.model.NotificationStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private UUID id;
    private String eventId;
    private NotificationChannel channel;
    private String recipient;
    private String subject;
    private String body;
    private NotificationPriority priority;
    private NotificationStatus status;
    private int retryCount;
    private int maxRetries;
    private Instant nextRetryAt;
    private Instant createdAt;
    private Instant updatedAt;
}
