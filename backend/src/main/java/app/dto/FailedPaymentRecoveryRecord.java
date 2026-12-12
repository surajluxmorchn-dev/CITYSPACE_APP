package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class FailedPaymentRecoveryRecord {

    private String originalPaymentId;
    private String bookingId;
    private String transactionId;

    private BigDecimal amount;

    private Integer retryAttempts;

    private String latestRetryStatus;

    private Boolean recovered;

    private LocalDateTime lastRetryDate;
}