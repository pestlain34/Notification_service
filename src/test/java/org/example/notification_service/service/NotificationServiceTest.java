package org.example.notification_service.service;

import org.example.notification_service.channel.ChannelRouter;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.*;
import org.example.notification_service.domain.repository.NotificationRepository;
import org.example.notification_service.dto.event.NotificationEvent;
import org.example.notification_service.dto.response.NotificationResponse;
import org.example.notification_service.mapper.NotificationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationTemplateService notificationTemplateService;
    @Mock
    private TemplateRender templateRender;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private ChannelRouter channelRouter;
    @Mock
    private DeliveryLogService deliveryLogService;
    @Mock
    private NotificationMapper notificationMapper;
    @Mock
    private RateLimitService rateLimitService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void success() {
        NotificationEvent event = NotificationEvent.builder()
                .templateName("welcome")
                .channel(NotificationChannel.EMAIL)
                .recipient("user@test.com")
                .priority(NotificationPriority.HIGH)
                .maxRetries(3)
                .build();
        NotificationTemplate template = NotificationTemplate.builder()
                .name("welcome")
                .bodyTemplate("Hello!")
                .channel(NotificationChannel.EMAIL)
                .active(true)
                .build();
        NotificationResponse response = NotificationResponse.builder()
                        .id(UUID.randomUUID())
                                .eventId("52")
                                        .build();
        when(notificationTemplateService.callFindByName("welcome")).thenReturn(template);
        when(templateRender.render(any(), any())).thenReturn("Hello!");
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(rateLimitService.isAllowed(NotificationChannel.EMAIL)).thenReturn(true);
        NotificationSender senderMock = mock(NotificationSender.class);
        when(channelRouter.dispatch(any())).thenReturn(senderMock);
        when(notificationMapper.toResponse(any())).thenReturn(response);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        notificationService.processNotification(event);
        verify(notificationRepository, times(2)).save(captor.capture());
        Notification saved = captor.getAllValues().get(1);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.SENT);
    }
    @Test
    void failed() {
        NotificationEvent event = NotificationEvent.builder()
                .templateName("welcome")
                .channel(NotificationChannel.EMAIL)
                .recipient("user@test.com")
                .priority(NotificationPriority.HIGH)
                .maxRetries(3)
                .build();
        NotificationTemplate template = NotificationTemplate.builder()
                .name("welcome")
                .bodyTemplate("Hello!")
                .channel(NotificationChannel.EMAIL)
                .active(true)
                .build();
        NotificationResponse response = NotificationResponse.builder()
                .id(UUID.randomUUID())
                .eventId("52")
                .build();
        when(notificationTemplateService.callFindByName("welcome")).thenReturn(template);
        when(templateRender.render(any(), any())).thenReturn("Hello!");
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(rateLimitService.isAllowed(NotificationChannel.EMAIL)).thenReturn(true);
        NotificationSender senderMock = mock(NotificationSender.class);
        doThrow(new RuntimeException("send failed")).when(senderMock).send(any());
        when(channelRouter.dispatch(any())).thenReturn(senderMock);
        when(notificationMapper.toResponse(any())).thenReturn(response);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        notificationService.processNotification(event);
        verify(notificationRepository, times(2)).save(captor.capture());
        Notification saved = captor.getAllValues().get(1);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(saved.getNextRetryAt()).isNotNull();
    }
    @Test
    void rateLimitExceeded() {
        NotificationEvent event = NotificationEvent.builder()
                .templateName("welcome")
                .channel(NotificationChannel.EMAIL)
                .recipient("user@test.com")
                .priority(NotificationPriority.HIGH)
                .maxRetries(3)
                .build();
        NotificationTemplate template = NotificationTemplate.builder()
                .name("welcome")
                .bodyTemplate("Hello!")
                .channel(NotificationChannel.EMAIL)
                .active(true)
                .build();
        NotificationResponse response = NotificationResponse.builder()
                .id(UUID.randomUUID())
                .eventId("52")
                .build();
        when(notificationTemplateService.callFindByName("welcome")).thenReturn(template);
        when(templateRender.render(any(), any())).thenReturn("Hello!");
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(rateLimitService.isAllowed(NotificationChannel.EMAIL)).thenReturn(false);
        when(notificationMapper.toResponse(any())).thenReturn(response);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        notificationService.processNotification(event);
        verify(notificationRepository, times(2)).save(captor.capture());
        Notification saved = captor.getAllValues().get(1);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.RATE_LIMITED);
        assertThat(saved.getNextRetryAt()).isNotNull();
    }

}
