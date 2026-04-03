package org.example.notification_service.service;

import lombok.RequiredArgsConstructor;
import org.example.notification_service.channel.ChannelRouter;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationStatus;
import org.example.notification_service.domain.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RetryService {
    private final NotificationRepository notificationRepository;
    private final ChannelRouter channelRouter;
    private final DeliveryLogService deliveryLogService;
    @Value("${notification.retry.base-delay-seconds}")
    private long baseDelay;
    @Value("${notification.retry.max-delay-seconds}")
    private long maxDelay;

    public void retry(Notification notification){
        notification.setRetryCount(notification.getRetryCount() + 1);
        NotificationSender sender = channelRouter.dispatch(notification);
        long start = System.currentTimeMillis();
        try{
            sender.send(notification);
        }
        catch(Exception e){
            if (notification.getRetryCount() >= notification.getMaxRetries()) {
                notification.setStatus(NotificationStatus.DLQ);
                notification.setNextRetryAt(null);
            } else {
                long delay = Math.min(baseDelay * (long) Math.pow(2, notification.getRetryCount()), maxDelay);
                notification.setNextRetryAt(Instant.now().plusSeconds(delay));
            }
            notificationRepository.save(notification);
            deliveryLogService.log(
                    notification,
                    notification.getChannel(),
                    notification.getStatus(),
                    notification.getRetryCount() + 1,
                    e.getMessage(),
                    System.currentTimeMillis() - start
            );
            return;
        }
        notification.setStatus(NotificationStatus.SENT);
        notification.setNextRetryAt(null);
        notificationRepository.save(notification);
        deliveryLogService.log(
                notification,
                notification.getChannel(),
                notification.getStatus(),
                notification.getRetryCount() + 1,
                null,
                System.currentTimeMillis() - start


        );


    }
}
