package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import app.util.PerformanceStatus;
import app.util.VendorCategory;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorPerformanceDto {

    private Long performId;

    private String vendorId;

    private String vendorName;

    private String businessName;

    private VendorCategory category;

    private Long totalBookings;

    private Long completedBookings;

    private Long cancelledBookings;

    private BigDecimal averageRating;

    private BigDecimal fulfillmentRate;

    private BigDecimal cancellationRate;

    private BigDecimal totalEarnings;

    private PerformanceStatus performanceStatus;

    private LocalDate periodStartDate;

    private LocalDate periodEndDate;

    private LocalDateTime calculatedAt;

    // Newly added fields

    private Long totalReviews;

    private BigDecimal earningsGrowthPercentage;

    private BigDecimal ratingGrowthPercentage;

    private BigDecimal fulfillmentGrowthPercentage;

    private BigDecimal cancellationGrowthPercentage;

    private BigDecimal bookingsGrowthPercentage;
}