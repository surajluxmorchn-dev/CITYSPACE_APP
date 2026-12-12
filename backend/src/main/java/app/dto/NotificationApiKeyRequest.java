package app.dto;

import java.time.LocalDateTime;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


import lombok.Data;

@Data
public class NotificationApiKeyRequest {


    // API Key Name
    @NotBlank(message = "API key name is required")
    @Size(min = 3, max = 100, message = "API key name must be between 3 and 100 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9][a-zA-Z0-9 _-]*$",
        message = "API key name can contain only letters, numbers, spaces, hyphens and underscores"
    )
    private String keyName;

    // Notification Channel
    @NotBlank(message = "Notification channel is required")
    @Pattern(
        regexp = "^(EMAIL|SMS|PUSH)$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Channel must be EMAIL, SMS or PUSH"
    )
    private String channel;

    // Expiration Date
    @NotNull(message = "Expiration date is required")
    @Future(message = "Expiration date must be in the future")

    


    private LocalDateTime expiresAt;
}