package app.service;

import java.util.List;

import app.dto.NotificationMessageTemplateRequest;
import app.dto.NotificationMessageTemplateResponse;

public interface NotificationMessageTemplateService {

    // Fetch all message templates
    List<NotificationMessageTemplateResponse> getAllTemplates();

    // Fetch message template by ID
    NotificationMessageTemplateResponse getTemplateById(Long templateId);

    // Create a new message template
    NotificationMessageTemplateResponse createTemplate(
            NotificationMessageTemplateRequest request);

    // Update an existing message template
    NotificationMessageTemplateResponse updateTemplate(
            Long templateId,
            NotificationMessageTemplateRequest request);
}