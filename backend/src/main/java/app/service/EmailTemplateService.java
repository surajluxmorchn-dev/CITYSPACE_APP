package app.service;

import java.util.List;

import app.dto.EmailTemplateRequest;
import app.dto.EmailTemplateResponse;

public interface EmailTemplateService {

    List<EmailTemplateResponse> getAllTemplates();

    EmailTemplateResponse getTemplateById(Long id);

    Long createTemplate(EmailTemplateRequest request);

    boolean updateTemplate(Long id, EmailTemplateRequest request);

    boolean deleteTemplate(Long id);

    List<EmailTemplateResponse> searchTemplates(
            String keyword, String category, String status);

    int getTotalTemplates();

    int getActiveTemplates();

    int getInactiveTemplates();
}