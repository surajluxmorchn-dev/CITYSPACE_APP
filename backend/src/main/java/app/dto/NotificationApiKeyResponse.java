package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotificationApiKeyResponse {

    private Long apiKeyId;

    private String keyName;

    private String apiKey;

    private String maskedKey;

    private String channel;

    private LocalDateTime expiresAt;

    private LocalDateTime lastUsedAt;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime revokedAt;
}