package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotificationGatewayConfigResponse {

    private Long configId;

    private String channel;

    private String provider;

    private String senderEmail;

    private String senderId;

    private String connectionStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}