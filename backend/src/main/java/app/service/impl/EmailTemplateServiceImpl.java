package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.EmailTemplateDao;
import app.dto.EmailTemplateRequest;
import app.dto.EmailTemplateResponse;
import app.entity.EmailTemplate;
import app.service.EmailTemplateService;

@Service
public class EmailTemplateServiceImpl implements EmailTemplateService {

    @Autowired
    private EmailTemplateDao emailTemplateDao;

    @Override
    public List<EmailTemplateResponse> getAllTemplates() {

        return emailTemplateDao.getAllTemplates()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EmailTemplateResponse getTemplateById(Long id) {

        EmailTemplate template = emailTemplateDao.getTemplateById(id);

        if (template == null) {
            throw new IllegalArgumentException(
                    "Email template not found with ID: " + id);
        }

        return convertToResponse(template);
    }

    @Override
    public Long createTemplate(EmailTemplateRequest request) {

        validateRequest(request);

        EmailTemplate template = convertToEntity(request);

        if (template.getStatus() == null
                || template.getStatus().isBlank()) {
            template.setStatus("Active");
        }

        return emailTemplateDao.createTemplate(template);
    }

    @Override
    public boolean updateTemplate(
            Long id, EmailTemplateRequest request) {

        EmailTemplate existing = emailTemplateDao.getTemplateById(id);

        if (existing == null) {
            throw new IllegalArgumentException(
                    "Email template not found with ID: " + id);
        }

        validateRequest(request);

        EmailTemplate template = convertToEntity(request);

        return emailTemplateDao.updateTemplate(id, template) > 0;
    }

    @Override
    public boolean deleteTemplate(Long id) {

        EmailTemplate existing = emailTemplateDao.getTemplateById(id);

        if (existing == null) {
            throw new IllegalArgumentException(
                    "Email template not found with ID: " + id);
        }

        return emailTemplateDao.deleteTemplate(id) > 0;
    }

    @Override
    public List<EmailTemplateResponse> searchTemplates(
            String keyword, String category, String status) {

        return emailTemplateDao.searchTemplates(keyword, category, status)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public int getTotalTemplates() {
        return emailTemplateDao.getTotalTemplates();
    }

    @Override
    public int getActiveTemplates() {
        return emailTemplateDao.getActiveTemplates();
    }

    @Override
    public int getInactiveTemplates() {
        return emailTemplateDao.getInactiveTemplates();
    }

    private void validateRequest(EmailTemplateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Email template request is required");
        }

        if (request.getTemplateName() == null
                || request.getTemplateName().isBlank()) {
            throw new IllegalArgumentException(
                    "Template name is required");
        }

        if (request.getSubject() == null
                || request.getSubject().isBlank()) {
            throw new IllegalArgumentException(
                    "Email subject is required");
        }

        if (request.getEmailBody() == null
                || request.getEmailBody().isBlank()) {
            throw new IllegalArgumentException(
                    "Email body is required");
        }
    }

    private EmailTemplate convertToEntity(EmailTemplateRequest request) {

        EmailTemplate template = new EmailTemplate();

        template.setTemplateName(request.getTemplateName());
        template.setSubject(request.getSubject());
        template.setDescription(request.getDescription());
        template.setEmailBody(request.getEmailBody());
        template.setCategory(request.getCategory());
        template.setStatus(request.getStatus());

        return template;
    }

    private EmailTemplateResponse convertToResponse(
            EmailTemplate template) {

        EmailTemplateResponse response = new EmailTemplateResponse();

        response.setId(template.getId());
        response.setTemplateName(template.getTemplateName());
        response.setSubject(template.getSubject());
        response.setDescription(template.getDescription());
        response.setEmailBody(template.getEmailBody());
        response.setCategory(template.getCategory());
        response.setStatus(template.getStatus());
        response.setCreatedAt(template.getCreatedAt());
        response.setUpdatedAt(template.getUpdatedAt());

        return response;
    }
}