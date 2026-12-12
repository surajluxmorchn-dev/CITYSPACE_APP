package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AdminCancelledBookingSummaryResponse {

    private long cancelled;
    private long total;
    private BigDecimal totalCancelledRevenue;
    private BigDecimal totalRefundAmount;
    private BigDecimal cancellationRatePercent;
}