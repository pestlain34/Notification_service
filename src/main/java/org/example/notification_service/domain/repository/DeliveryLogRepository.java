package org.example.notification_service.domain.repository;

import org.example.notification_service.domain.model.DeliveryLog;
import org.example.notification_service.domain.model.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryLogRepository  extends JpaRepository<DeliveryLog, UUID> {
    List<DeliveryLog> findByChannel(NotificationChannel channel);
}