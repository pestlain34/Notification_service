package org.example.notification_service.service;

import org.example.notification_service.exception.NotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.notification_service.domain.model.NotificationTemplate;
import org.example.notification_service.domain.repository.NotificationTemplateRepository;
import org.example.notification_service.dto.request.CreateTemplateRequest;
import org.example.notification_service.dto.request.UpdateTemplateRequest;
import org.example.notification_service.dto.response.TemplateResponse;
import org.example.notification_service.mapper.NotificationTemplateMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationTemplateService {
    private final NotificationTemplateRepository notificationTemplateRepository;
    private final NotificationTemplateMapper notificationTemplateMapper;

    @Transactional
    public TemplateResponse createTemplate(CreateTemplateRequest request){
        NotificationTemplate notificationTemplate = notificationTemplateMapper.toEntity(request);
        NotificationTemplate saved = notificationTemplateRepository.save(notificationTemplate);
        return notificationTemplateMapper.toResponse(saved);
    }
    public TemplateResponse getTemplate(UUID templateId){
        NotificationTemplate notificationTemplate = notificationTemplateRepository.findById(templateId)
                .orElseThrow(()->new NotFoundException("Not found template: " + templateId));
        return notificationTemplateMapper.toResponse(notificationTemplate);
    }
    @Transactional
    public TemplateResponse updateTemplate(UUID templateId, UpdateTemplateRequest request){
        NotificationTemplate notificationTemplate = notificationTemplateRepository.findById(templateId)
                .orElseThrow(()->new NotFoundException("Not found template: " + templateId));
        notificationTemplate.setBodyTemplate(request.getBodyTemplate());
        notificationTemplate.setSubjectTemplate(request.getSubjectTemplate());
        notificationTemplate.setName(request.getName());
        notificationTemplate.setChannel(request.getChannel());
        NotificationTemplate updated = notificationTemplateRepository.save(notificationTemplate);
        return notificationTemplateMapper.toResponse(updated);
    }

    public Page<TemplateResponse> getAllTemplates(Pageable pageable) {
        Page<NotificationTemplate> page = notificationTemplateRepository.findAll(pageable);
        return page.map(notificationTemplateMapper::toResponse);
    }

    public TemplateResponse deleteTemplate(UUID templateId) {
        NotificationTemplate notificationTemplate = notificationTemplateRepository.findById(templateId)
                .orElseThrow(()->new NotFoundException("Not found template: " + templateId));
        notificationTemplate.setActive(false);
        NotificationTemplate updated = notificationTemplateRepository.save(notificationTemplate);
        return notificationTemplateMapper.toResponse(updated);
    }
    public NotificationTemplate callFindByName(String name){
        return notificationTemplateRepository.findByName(name)
                .orElseThrow(()-> new NotFoundException("Not found template"));
    }
}
