package org.example.notification_service.mapper;

import lombok.RequiredArgsConstructor;
import org.example.notification_service.domain.model.NotificationTemplate;
import org.example.notification_service.dto.request.CreateTemplateRequest;
import org.example.notification_service.dto.response.TemplateResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationTemplateMapper {
    public TemplateResponse toResponse(NotificationTemplate  entity){
        if(entity == null) return null;
        return TemplateResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .channel(entity.getChannel())
                .subjectTemplate(entity.getSubjectTemplate())
                .bodyTemplate(entity.getBodyTemplate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .active(true)
                .build();
    }
    public NotificationTemplate toEntity(CreateTemplateRequest request){
        return NotificationTemplate.builder()
                .name(request.getName())
                .channel(request.getChannel())
                .subjectTemplate(request.getSubjectTemplate())
                .bodyTemplate(request.getBodyTemplate())
                .active(true)
                .build();
    }
}
