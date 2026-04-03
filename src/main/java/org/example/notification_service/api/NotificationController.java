package org.example.notification_service.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.notification_service.dto.event.NotificationEvent;
import org.example.notification_service.dto.response.NotificationResponse;
import org.example.notification_service.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody NotificationEvent event
    ){
        NotificationResponse response = notificationService.processNotification(event);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotification(
            @PathVariable UUID id
    ){
        NotificationResponse response = notificationService.findById(id);
        return ResponseEntity.ok(response);
    }
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getAllNotifications(Pageable pageable){
        Page<NotificationResponse> response = notificationService.getAllNotifications(pageable);
        return ResponseEntity.ok(response);
    }

}
