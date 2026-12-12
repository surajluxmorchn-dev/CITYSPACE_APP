package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotificationMessageTemplateResponse {

    private Long templateId;

    private String templateName;

    private String channel;

    private String triggerName;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}