package app.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminBookingDashboardResponse {

    private AdminBookingSummaryResponse all;
    private AdminPendingBookingSummaryResponse pending;
    private AdminConfirmedBookingSummaryResponse confirmed;
    private AdminCancelledBookingSummaryResponse cancelled;
    private BigDecimal cancellationRatePercent;
    private AdminBookingComparisonResponse comparison;
}