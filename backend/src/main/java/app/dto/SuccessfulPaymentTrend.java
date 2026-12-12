package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuccessfulPaymentTrend {

    // PERIOD DETAILS

    private String period;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    // CURRENT PERIOD

    private Long successfulPayments;

    private BigDecimal totalAmountReceived;

    // PREVIOUS PERIOD

    private Long previousSuccessfulPayments;

    private BigDecimal previousTotalAmountReceived;

    // GROWTH METRICS

    private BigDecimal paymentCountGrowth;

    private BigDecimal amountGrowth;
}