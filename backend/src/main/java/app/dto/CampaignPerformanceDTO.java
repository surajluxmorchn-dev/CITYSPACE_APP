package app.dto;

import java.math.BigDecimal;

import app.util.CampaignStatus;
import app.util.CampaignType;
import app.util.DiscountType;
import lombok.Data;

@Data
public class CampaignPerformanceDTO {

    private Long campaignId;

    private String campaignName;

    private CampaignType campaignType;

    private DiscountType discountType;

    private CampaignStatus campaignStatus;

    private Long redemptionCount;

    private BigDecimal totalDiscountGiven;

    private Long viewCount;

    private BigDecimal conversionRate;
}