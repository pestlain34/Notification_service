package org.example.notification_service.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.notification_service.dto.request.CreateTemplateRequest;
import org.example.notification_service.dto.request.UpdateTemplateRequest;
import org.example.notification_service.dto.response.TemplateResponse;
import org.example.notification_service.service.NotificationTemplateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
@Tag(
        name= "NotificationsTemplate",
        description = "Управление шаблонами уведомлений"
)
public class NotificationTemplateController {
    private final NotificationTemplateService notificationTemplateService;

    @PostMapping
    public ResponseEntity<TemplateResponse> createTemplate(
            @Valid @RequestBody CreateTemplateRequest request
    ){
        TemplateResponse response = notificationTemplateService.createTemplate(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<TemplateResponse> getTemplate(
            @PathVariable UUID id
    ){
        TemplateResponse response = notificationTemplateService.getTemplate(id);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}")
    public ResponseEntity<TemplateResponse> updateTemplate(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTemplateRequest request
    ){
        TemplateResponse response = notificationTemplateService.updateTemplate(id, request);
        return ResponseEntity.ok(response);
    }
    @GetMapping
    public ResponseEntity<Page<TemplateResponse>> getAllTemplates(Pageable pageable){
        Page<TemplateResponse> ListResponse = notificationTemplateService.getAllTemplates(pageable);
        return ResponseEntity.ok(ListResponse);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<TemplateResponse> deleteTemplate(
            @PathVariable UUID id
    ){
        TemplateResponse response = notificationTemplateService.deleteTemplate(id);
        return ResponseEntity.ok(response);
    }

}
