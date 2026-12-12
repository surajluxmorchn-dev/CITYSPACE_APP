package app.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class FailedPaymentRecoveryResponse {

    private Long totalFailedPaymentsWithRetry;

    private Long totalRetryAttempts;

    private Long recoveredPayments;

    private Long unsuccessfulPayments;

    private BigDecimal recoveryPercentage;

    private List<FailedPaymentRecoveryRecord> recoveryRecords;
}