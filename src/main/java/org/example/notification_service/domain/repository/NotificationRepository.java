package org.example.notification_service.domain.repository;

import org.example.notification_service.domain.model.Notification;
import org.example.notification_service.domain.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository  extends JpaRepository<Notification, UUID> {
    List<Notification> findByEventId(String eventId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByEventIdAndStatus(String eventId, NotificationStatus status);
    List<Notification> findByStatusInAndNextRetryAtBefore(
            List<NotificationStatus> status, Instant now
    );


}
