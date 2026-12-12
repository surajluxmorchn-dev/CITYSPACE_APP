package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.CampaignStatus;
import app.util.CampaignType;
import lombok.Data;

@Data
public class CouponUsageDTO {

    private Long usageLimitId;

    private Long campaignId;

    private Long couponId;

    private String couponCode;

    private String campaignName;

    private CampaignType campaignType;

    private Integer perUserLimit;

    private Integer globalLimit;

    private Long totalUsage;

    private Long reservedUsage;

    private Long remainingUsage;

    private BigDecimal minimumOrderValue;

    private BigDecimal maximumDiscount;

    private BigDecimal usagePercentage;

    private Boolean unlimitedUsage;

    private Boolean limitReached;

    private CampaignStatus campaignStatus;

    private Long version;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}