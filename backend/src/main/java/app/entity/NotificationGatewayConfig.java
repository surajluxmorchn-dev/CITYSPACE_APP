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
@Table(name = "notification_gateway_config")
public class NotificationGatewayConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    private Long configId;

    @Column(name = "channel", nullable = false, unique = true)
    private String channel;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "sender_email")
    private String senderEmail;

    @Column(name = "sender_id")
    private String senderId;

    @Column(name = "connection_status")
    private String connectionStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}