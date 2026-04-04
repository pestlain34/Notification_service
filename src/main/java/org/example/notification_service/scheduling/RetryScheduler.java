package org.example.notification_service.scheduling;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationStatus;
import org.example.notification_service.domain.repository.NotificationRepository;
import org.example.notification_service.service.RetryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RetryScheduler {
    private final RetryService retryService;
    private final NotificationRepository notificationRepository;

    @Scheduled(fixedDelay = 10000)
    public void retryNotification(){
        List<NotificationStatus> statuses = List.of(NotificationStatus.FAILED, NotificationStatus.RATE_LIMITED);
        List<Notification> notifications = notificationRepository.findByStatusInAndNextRetryAtBefore(
                statuses,
                Instant.now()
        );
        for(Notification notification:notifications){
            retryService.retry(notification);
        }
    }

}
