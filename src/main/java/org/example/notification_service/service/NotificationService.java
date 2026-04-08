package org.example.notification_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.channel.ChannelRouter;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationStatus;
import org.example.notification_service.domain.model.NotificationTemplate;
import org.example.notification_service.domain.repository.NotificationRepository;
import org.example.notification_service.dto.event.NotificationEvent;
import org.example.notification_service.dto.response.NotificationResponse;
import org.example.notification_service.exception.NotFoundException;
import org.example.notification_service.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationTemplateService notificationTemplateService;
    private final TemplateRender templateRender;
    private final NotificationRepository notificationRepository;
    private final ChannelRouter channelRouter;
    private final DeliveryLogService deliveryLogService;
    private final NotificationMapper notificationMapper;
    private  final RateLimitService rateLimitService;
    @Value("${notification.retry.base-delay-seconds}")
    private long baseDelay;
    public NotificationResponse processNotification(NotificationEvent event){
        NotificationTemplate template = notificationTemplateService.callFindByName(event.getTemplateName());
        String bodyAfterRender = templateRender.render(template.getBodyTemplate(), event.getVariables());
        String subjectAfterRender = null;
        if(template.getSubjectTemplate() != null){
            subjectAfterRender = templateRender.render(template.getSubjectTemplate(), event.getVariables());
        }

        Notification notification = Notification.builder()
                .eventId(event.getEventId())
                .channel(event.getChannel())
                .recipient(event.getRecipient())
                .subject(subjectAfterRender)
                .body(bodyAfterRender)
                .priority(event.getPriority())
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .maxRetries(event.getMaxRetries())
                .build();
        notificationRepository.save(notification);
        if(!rateLimitService.isAllowed(notification.getChannel())){
            notification.setStatus(NotificationStatus.RATE_LIMITED);
            notification.setNextRetryAt(Instant.now().plusSeconds(60));
            notificationRepository.save(notification);
            return notificationMapper.toResponse(notification);
        }
        NotificationSender notificationSender = channelRouter.dispatch(notification);
        long start = System.currentTimeMillis();
        try{
            notificationSender.send(notification);
        }
        catch(Exception e){
            notification.setStatus(NotificationStatus.FAILED);
            notification.setNextRetryAt(Instant.now().plusSeconds(baseDelay));
            deliveryLogService.log(notification, notification.getChannel(), NotificationStatus.FAILED,notification.getRetryCount() + 1, e.getMessage(), System.currentTimeMillis() - start);
            notificationRepository.save(notification);
            log.warn("Failed to send notification: {}", e.getMessage());
            return notificationMapper.toResponse(notification);
        }
        deliveryLogService.log(notification, notification.getChannel(), NotificationStatus.SENT,notification.getRetryCount() + 1, null, System.currentTimeMillis() - start);
        notification.setStatus(NotificationStatus.SENT);
        notificationRepository.save(notification);
        return notificationMapper.toResponse(notification);

    }
    public NotificationResponse findById(UUID id){
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(()->new NotFoundException("Not found notification: " + id));
        return notificationMapper.toResponse(notification);

    }
    public Page<NotificationResponse> getAllNotifications(Pageable pageable){
        Page<Notification> page = notificationRepository.findAll(pageable);
        return page.map(notificationMapper::toResponse);
    }
}
