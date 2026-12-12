package app.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class FailedPaymentSummary {
    // Current 30-day summary
    private Long totalFailedAttempts;
    private BigDecimal failedPaymentRate;
    private BigDecimal revenueAtRisk;
    private BigDecimal recoveryByRetryPercentage;

    // Previous 30-day summary
    private Long previousFailedAttempts;
    private BigDecimal previousFailedPaymentRate;
    private BigDecimal previousRevenueAtRisk;
    private BigDecimal previousRecoveryPercentage;

    // Growth and comparison metrics
    private BigDecimal failedAttemptsGrowth;
    private BigDecimal failedPaymentRateChange;
    private BigDecimal revenueAtRiskGrowth;
    private BigDecimal recoveryRateChange;

    // Existing DAO summary and comparison fields
    private Long totalFailedPayments;
    private BigDecimal totalFailedAmount;
    private BigDecimal averageFailedAmount;
    private BigDecimal failureRate;
    private Long previous30DayFailedPayments;
    private BigDecimal previous30DayFailedAmount;
    private BigDecimal failedPaymentsChangePercentage;
    private BigDecimal failedAmountChangePercentage;
}
