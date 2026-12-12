package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "payment_gateway_config")
public class PaymentGatewayConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    private Long configId;

    @Column(name = "razorpay_key_id", nullable = false)
    private String razorpayKeyId;

    @Column(name = "razorpay_key_secret", nullable = false)
    private String razorpayKeySecret;

    @Column(name = "webhook_secret")
    private String webhookSecret;

    @Column(name = "webhook_url")
    private String webhookUrl;

    @Column(name = "environment", nullable = false)
    private String environment;

    @Column(name = "gateway_enabled", nullable = false)
    private Boolean gatewayEnabled = false;

    @Column(name = "connection_status")
    private String connectionStatus = "DISCONNECTED";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}