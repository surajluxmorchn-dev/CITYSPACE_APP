package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class CouponSummaryResponse {

    private int totalCoupons;
    private int activeCoupons;
    private int expiredCoupons;

    private long totalCouponUsage;

    private BigDecimal monthOverMonthGrowth;

    private int totalCouponsPercentage;
    private int activeCouponsPercentage;
    private int expiredCouponPercentage;
}