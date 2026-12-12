package app.dao;

import java.util.List;

import app.entity.NotificationMessageTemplate;

public interface NotificationMessageTemplateDao {

    // Fetch all message templates
    List<NotificationMessageTemplate> getAllTemplates();

    // Fetch message template by ID
    NotificationMessageTemplate getTemplateById(Long templateId);

    // Insert a new message template and return generated ID
    Long insertTemplate(NotificationMessageTemplate template);

    // Update an existing message template
    int updateTemplate(NotificationMessageTemplate template);
}