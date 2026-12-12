package app.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


import lombok.Data;

@Data
public class NotificationGatewayConfigRequest {


    // Notification Channel
    @NotBlank(message = "Notification channel is required")
    @Pattern(
        regexp = "^(EMAIL|SMS|PUSH)$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Channel must be EMAIL, SMS or PUSH"
    )
    private String channel;

    // Gateway Provider
    @NotBlank(message = "Gateway provider is required")
    @Size(max = 100, message = "Provider name cannot exceed 100 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9][a-zA-Z0-9 _.-]*$",
        message = "Provider contains invalid characters"
    )
    private String provider;

    // Sender Email
    @Email(message = "Please provide a valid sender email address")
    @Size(max = 150, message = "Sender email cannot exceed 150 characters")
    private String senderEmail;

    // Sender ID
    @Size(max = 50, message = "Sender ID cannot exceed 50 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9_-]*$",
        message = "Sender ID can contain only letters, numbers, hyphens and underscores"
    )

   

    private String senderId;
}