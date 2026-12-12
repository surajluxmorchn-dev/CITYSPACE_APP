package app.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorPerformanceTrendDto {

    private String periodLabel;

    private Long totalBookings;

    private Long completedBookings;

    private Long cancelledBookings;

    private BigDecimal earnings;

    private BigDecimal averageRating;

    // Newly added fields

    private BigDecimal fulfillmentRate;

    private BigDecimal cancellationRate;
}