package app.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorPerformanceSummaryDto {

    private Long totalVendors;

    private Long topPerformers;

    private Long averagePerformers;

    private Long needsImprovement;

    private Long unclassifiedVendors;

    private Long totalBookings;

    private Long completedBookings;

    private Long cancelledBookings;

    private BigDecimal averageRating;

    private BigDecimal overallFulfillmentRate;

    private BigDecimal overallCancellationRate;

    private BigDecimal totalEarnings;

    // Newly added fields

    private Long totalReviews;

    private BigDecimal ratingGrowthPercentage;

    private BigDecimal fulfillmentGrowthPercentage;

    private BigDecimal cancellationGrowthPercentage;

    private BigDecimal bookingsGrowthPercentage;

    private BigDecimal earningsGrowthPercentage;
}