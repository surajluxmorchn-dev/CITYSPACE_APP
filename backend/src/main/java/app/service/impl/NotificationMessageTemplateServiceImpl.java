package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.NotificationMessageTemplateDao;
import app.dto.NotificationMessageTemplateRequest;
import app.dto.NotificationMessageTemplateResponse;
import app.entity.NotificationMessageTemplate;
import app.exception.NotificationMessageTemplateNotFoundException;
import app.exception.DuplicateNotificationMessageTemplateException;
import app.exception.NotificationMessageTemplateOperationException;
import app.mapper.NotificationMessageTemplateMapper;
import app.service.NotificationMessageTemplateService;

@Service
@Transactional
public class NotificationMessageTemplateServiceImpl
        implements NotificationMessageTemplateService {

    @Autowired
    private NotificationMessageTemplateDao notificationMessageTemplateDao;

    @Autowired
    private NotificationMessageTemplateMapper notificationMessageTemplateMapper;

    // Fetch all message templates
    @Override
    @Transactional(readOnly = true)
    public List<NotificationMessageTemplateResponse> getAllTemplates() {

        List<NotificationMessageTemplate> templates =
                notificationMessageTemplateDao.getAllTemplates();

        return templates.stream()
                .map(notificationMessageTemplateMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fetch message template by ID
    @Override
    @Transactional(readOnly = true)
    public NotificationMessageTemplateResponse getTemplateById(Long templateId) {

        NotificationMessageTemplate template =
                notificationMessageTemplateDao.getTemplateById(templateId);

        if (template == null) {
            throw new NotificationMessageTemplateNotFoundException(
                    "Message template not found with ID: " + templateId);
        }

        return notificationMessageTemplateMapper.mapToResponse(template);
    }

    // Create a new message template
    @Override
    public NotificationMessageTemplateResponse createTemplate(
            NotificationMessageTemplateRequest request) {

        validateDuplicateTemplate(
                request.getTemplateName(),
                request.getChannel(),
                null
        );

        NotificationMessageTemplate template =
                new NotificationMessageTemplate();

        template.setTemplateName(request.getTemplateName().trim());
        template.setChannel(request.getChannel().trim().toUpperCase());
        template.setTriggerName(request.getTriggerName().trim());
        template.setStatus("DRAFT");

        // Insert and retrieve generated template ID
        Long templateId =
                notificationMessageTemplateDao.insertTemplate(template);

        if (templateId == null || templateId <= 0) {
            throw new NotificationMessageTemplateOperationException(
                    "Failed to create message template");
        }

        // Retrieve newly created template
        NotificationMessageTemplate savedTemplate =
                notificationMessageTemplateDao.getTemplateById(templateId);

        if (savedTemplate == null) {
            throw new NotificationMessageTemplateOperationException(
                    "Created template could not be retrieved");
        }

        return notificationMessageTemplateMapper.mapToResponse(savedTemplate);
    }

    // Update an existing message template
    @Override
    public NotificationMessageTemplateResponse updateTemplate(
            Long templateId,
            NotificationMessageTemplateRequest request) {

        NotificationMessageTemplate existingTemplate =
                notificationMessageTemplateDao.getTemplateById(templateId);

        if (existingTemplate == null) {
            throw new NotificationMessageTemplateNotFoundException(
                    "Message template not found with ID: " + templateId);
        }

        validateDuplicateTemplate(
                request.getTemplateName(),
                request.getChannel(),
                templateId
        );

        existingTemplate.setTemplateName(request.getTemplateName().trim());
        existingTemplate.setChannel(request.getChannel().trim().toUpperCase());
        existingTemplate.setTriggerName(request.getTriggerName().trim());

        // Preserve the existing status during update
        int result =
                notificationMessageTemplateDao.updateTemplate(existingTemplate);

        if (result <= 0) {
            throw new NotificationMessageTemplateOperationException(
                    "Failed to update message template with ID: " + templateId);
        }

        NotificationMessageTemplate updatedTemplate =
                notificationMessageTemplateDao.getTemplateById(templateId);

        if (updatedTemplate == null) {
            throw new NotificationMessageTemplateNotFoundException(
                    "Updated message template could not be retrieved with ID: "
                            + templateId);
        }

        return notificationMessageTemplateMapper.mapToResponse(updatedTemplate);
    }

    // Validate duplicate template name and channel
    private void validateDuplicateTemplate(
            String templateName,
            String channel,
            Long excludeTemplateId) {

        List<NotificationMessageTemplate> templates =
                notificationMessageTemplateDao.getAllTemplates();

        boolean duplicateExists = templates.stream()
                .anyMatch(template ->
                        template.getTemplateName().equalsIgnoreCase(templateName.trim())
                        && template.getChannel().equalsIgnoreCase(channel.trim())
                        && (excludeTemplateId == null
                        || !template.getTemplateId().equals(excludeTemplateId))
                );

        if (duplicateExists) {
            throw new DuplicateNotificationMessageTemplateException(
                    "A message template with this name and channel already exists");
        }
    }
}