package app.dao;

import java.util.List;

import app.entity.EmailTemplate;

public interface EmailTemplateDao {

    List<EmailTemplate> getAllTemplates();

    EmailTemplate getTemplateById(Long id);

    Long createTemplate(EmailTemplate template);

    int updateTemplate(Long id, EmailTemplate template);

    int deleteTemplate(Long id);

    List<EmailTemplate> searchTemplates(
            String keyword, String category, String status);

    int getTotalTemplates();

    int getActiveTemplates();

    int getInactiveTemplates();
}