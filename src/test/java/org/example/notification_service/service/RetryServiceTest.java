package org.example.notification_service.service;

import org.example.notification_service.channel.ChannelRouter;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.*;
import org.example.notification_service.domain.repository.NotificationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;


import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class RetryServiceTest {
    @Mock
    private ChannelRouter channelRouter;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private DeliveryLogService deliveryLogService;


    private RetryService retryService;
    @BeforeEach
    void setUp() {
        retryService = new RetryService(notificationRepository, channelRouter, deliveryLogService);
        ReflectionTestUtils.setField(retryService, "baseDelay", 10L);
        ReflectionTestUtils.setField(retryService, "maxDelay", 3600L);
    }

    @Test
    void successRetry(){
        Notification notification = Notification.builder()
                .retryCount(0)
                .maxRetries(3)
                .channel(NotificationChannel.EMAIL)
                .status(NotificationStatus.FAILED)
                .build();
        NotificationSender senderMock = mock(NotificationSender.class);
        when(channelRouter.dispatch(any())).thenReturn(senderMock);
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        retryService.retry(notification);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
    }
    @Test
    void retryExhausted(){
        Notification notification = Notification.builder()
                .retryCount(2)
                .maxRetries(3)
                .channel(NotificationChannel.EMAIL)
                .status(NotificationStatus.FAILED)
                .build();
        NotificationSender senderMock = mock(NotificationSender.class);
        doThrow(new RuntimeException("send failed")).when(senderMock).send(any());
        when(channelRouter.dispatch(any())).thenReturn(senderMock);
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        retryService.retry(notification);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.DLQ);
        assertThat(notification.getNextRetryAt()).isNull();
    }
    @Test
    void retryFailedAgain(){
        Notification notification = Notification.builder()
                .retryCount(1)
                .maxRetries(3)
                .channel(NotificationChannel.EMAIL)
                .status(NotificationStatus.FAILED)
                .build();
        NotificationSender senderMock = mock(NotificationSender.class);
        doThrow(new RuntimeException("send failed")).when(senderMock).send(any());
        when(channelRouter.dispatch(any())).thenReturn(senderMock);
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        retryService.retry(notification);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(notification.getNextRetryAt()).isNotNull();
        assertThat(notification.getRetryCount()).isEqualTo(2);
    }

}
