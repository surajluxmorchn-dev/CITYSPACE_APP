package app.mapper;

import org.springframework.stereotype.Component;

import app.dto.NotificationMessageTemplateResponse;
import app.entity.NotificationMessageTemplate;

@Component
public class NotificationMessageTemplateMapper {

    public NotificationMessageTemplateResponse mapToResponse(
            NotificationMessageTemplate template) {

        if (template == null) {
            return null;
        }

        NotificationMessageTemplateResponse response =
                new NotificationMessageTemplateResponse();

        response.setTemplateId(template.getTemplateId());
        response.setTemplateName(template.getTemplateName());
        response.setChannel(template.getChannel());
        response.setTriggerName(template.getTriggerName());
        response.setStatus(template.getStatus());
        response.setCreatedAt(template.getCreatedAt());
        response.setUpdatedAt(template.getUpdatedAt());

        return response;
    }
}