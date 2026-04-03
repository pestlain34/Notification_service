package org.example.notification_service.service;

import lombok.RequiredArgsConstructor;
import org.example.notification_service.domain.model.DeliveryLog;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;
import org.example.notification_service.domain.model.NotificationStatus;
import org.example.notification_service.domain.repository.DeliveryLogRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryLogService {
    private final DeliveryLogRepository deliveryLogRepository;
    public void log(
            Notification notification,
            NotificationChannel channel,
            NotificationStatus status,
            int attemptNumber,
            String errorMessage,
            Long durationMs
    ){
        DeliveryLog deliveryLog = DeliveryLog.builder()
                .notification(notification)
                .channel(channel)
                .status(status)
                .attemptNumber(attemptNumber)
                .errorMessage(errorMessage)
                .durationMs(durationMs)
                .build();
        deliveryLogRepository.save(deliveryLog);
    }
}
