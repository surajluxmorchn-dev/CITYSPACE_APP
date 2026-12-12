package app.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "payment_retry_history")
public class PaymentRetryHistory {

    @Id
    @Column(name = "retry_id")
    private String retryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_payment_id", nullable = false)
    private Payment originalPayment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "retry_payment_id")
    private Payment retryPayment;
    
    @Column(name = "retry_attempt")
    private Integer retryAttempt;

    @Column(name = "retry_status")
    private String retryStatus;

    @Column(name = "retry_date")
    private LocalDateTime retryDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (retryId == null) {
            retryId = UUID.randomUUID().toString();
        }

        if (retryDate == null) {
            retryDate = LocalDateTime.now();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}