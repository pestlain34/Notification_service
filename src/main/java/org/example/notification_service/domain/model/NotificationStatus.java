package org.example.notification_service.domain.model;

public enum NotificationStatus {
    PENDING,
    SENT,
    FAILED,
    PENDING_RETRY,
    DLQ,
    RATE_LIMITED
}
