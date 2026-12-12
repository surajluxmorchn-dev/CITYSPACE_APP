package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Data;

@Data
public class PaymentGatewayConfigRequest {

    @NotBlank(message = "Razorpay Key ID is required")
    @Pattern(
        regexp = "^rzp_(test|live)_[A-Za-z0-9]+$",
        message = "Invalid Razorpay Key ID format"
    )
    private String razorpayKeyId;

    // Required during creation; optional during update.
    private String razorpayKeySecret;

    // Optional webhook configuration.
    private String webhookSecret;

    @Pattern(
        regexp = "^(|https://.+)$",
        message = "Webhook URL must use HTTPS"
    )
    private String webhookUrl;

    @NotBlank(message = "Environment is required")
    @Pattern(
        regexp = "(?i)^(TEST|LIVE)$",
        message = "Environment must be TEST or LIVE"
    )
    private String environment;

    // Optional; ServiceImpl defaults to false during creation.
    private Boolean gatewayEnabled;
}