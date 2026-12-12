package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class OfferAnalyticsDTO {

    private Long redemptionCount;

    private BigDecimal totalDiscountGiven;

    private Long activeCampaigns;

    private Long ordersUsingCoupons;

    private Long currentMonthRedemptions;

    private Long previousMonthRedemptions;

    private BigDecimal redemptionGrowthPercentage;

    private BigDecimal currentMonthDiscount;

    private BigDecimal previousMonthDiscount;

    private BigDecimal discountGrowthPercentage;

    private BigDecimal conversionRate;

    private LocalDateTime fromDate;

    private LocalDateTime toDate;
}