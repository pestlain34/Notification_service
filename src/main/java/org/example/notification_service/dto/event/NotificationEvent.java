package org.example.notification_service.dto.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.notification_service.domain.model.NotificationChannel;
import org.example.notification_service.domain.model.NotificationPriority;

import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class NotificationEvent {
    @NotBlank
    private String templateName;
    private String eventId;
    @NotNull
    private NotificationChannel channel;
    @NotNull
    private String recipient;
    @NotNull
    private NotificationPriority priority;
    private Map<String, String> variables;
    private int maxRetries;
}
