package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class FailedPaymentRecoverySummaryResponse {

    private Long totalFailedPaymentsWithRetry;

    private Long totalRetryAttempts;

    private Long recoveredPayments;

    private Long unsuccessfulPayments;

    private BigDecimal recoveryPercentage;
} 