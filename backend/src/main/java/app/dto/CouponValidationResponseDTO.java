package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.CampaignStatus;
import app.util.CampaignType;
import app.util.DiscountType;
import lombok.Data;

@Data
public class CouponValidationResponseDTO {

    private Boolean valid;

    private String message;

    private Long campaignId;

    private Long couponId;

    private String couponCode;

    private String campaignName;

    private CampaignType campaignType;

    private DiscountType discountType;

    private BigDecimal discountValue;

    private BigDecimal eligibleOrderAmount;

    private BigDecimal discountAmount;

    private BigDecimal payableAmount;

    private BigDecimal minimumOrderValue;

    private BigDecimal maximumDiscount;

    private Long remainingUsage;

    private Long remainingUserUsage;

    private CampaignStatus campaignStatus;

    private LocalDateTime validUntil;
}