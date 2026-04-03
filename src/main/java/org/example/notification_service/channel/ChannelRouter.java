package org.example.notification_service.channel;

import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChannelRouter {
    private final Map<NotificationChannel, NotificationSender> senders;

    public ChannelRouter(List<NotificationSender> senders){
        this.senders = senders.stream()
                .collect(Collectors.toMap(
                        NotificationSender::supports,
                        Function.identity()
                ));
    }
    public NotificationSender dispatch(Notification entity){
        NotificationSender sender = senders.get(entity.getChannel());
        return sender;
    }
}
