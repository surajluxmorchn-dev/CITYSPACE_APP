package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class NotificationMessageTemplateRequest {

    @NotBlank(message = "Template name is required")
    @Size(max = 150, message = "Template name must not exceed 150 characters")
    private String templateName;

    @NotBlank(message = "Notification channel is required")
    @Pattern(
        regexp = "^(EMAIL|SMS)$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Channel must be either EMAIL or SMS"
    )
    private String channel;

    @NotBlank(message = "Trigger name is required")
    @Size(max = 150, message = "Trigger name must not exceed 150 characters")
    private String triggerName;
}