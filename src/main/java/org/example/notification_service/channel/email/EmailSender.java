package org.example.notification_service.channel.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service.channel.NotificationSender;
import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationChannel;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailSender implements NotificationSender {

    private final JavaMailSender mailSender;

    @Override
    public NotificationChannel supports(){
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification notification){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@notification-service.local");
        message.setTo(notification.getRecipient());
        message.setSubject(notification.getSubject() != null ? notification.getSubject() : "Notification");
        message.setText(notification.getBody());
        mailSender.send(message);
        log.info("Email sent to {}", notification.getRecipient());
    }
}
