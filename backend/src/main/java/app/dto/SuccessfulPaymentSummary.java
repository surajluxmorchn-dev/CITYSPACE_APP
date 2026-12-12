package app.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuccessfulPaymentSummary {

    // CURRENT PERIOD METRICS

    private Long totalSuccessfulPayments;

    private BigDecimal totalAmountReceived;

    private BigDecimal averagePaymentAmount;

    private BigDecimal successRate;

    // PREVIOUS PERIOD METRICS

    private Long previousSuccessfulPayments;

    private BigDecimal previousTotalAmount;

    private BigDecimal previousAveragePaymentAmount;

    private BigDecimal previousSuccessRate;

    // GROWTH METRICS

    private BigDecimal successfulPaymentsGrowth;

    private BigDecimal totalAmountGrowth;

    private BigDecimal averagePaymentGrowth;

    private BigDecimal successRateGrowth;
}