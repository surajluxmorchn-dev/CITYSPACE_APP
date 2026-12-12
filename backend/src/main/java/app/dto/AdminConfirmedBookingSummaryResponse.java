package app.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AdminConfirmedBookingSummaryResponse {

    private long confirmed;
    private long activeReservations;
    private long total;
    private BigDecimal totalRevenue;
}