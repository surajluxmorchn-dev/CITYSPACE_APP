package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentGatewayConfigResponse {

    private Long configId;

    private String razorpayKeyId;

    private String webhookUrl;

    private String environment;

    private Boolean gatewayEnabled;

    private String connectionStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}