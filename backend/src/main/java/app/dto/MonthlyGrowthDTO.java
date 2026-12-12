package app.dto;

import java.math.BigDecimal;

import app.util.CampaignType;
import lombok.Data;

@Data
public class MonthlyGrowthDTO {

    private CampaignType campaignType;

    private String currentMonth;

    private String previousMonth;

    private Long currentMonthCampaigns;

    private Long previousMonthCampaigns;

    private BigDecimal campaignGrowthPercentage;

    private Long currentMonthRedemptions;

    private Long previousMonthRedemptions;

    private BigDecimal redemptionGrowthPercentage;

    private BigDecimal currentMonthDiscount;

    private BigDecimal previousMonthDiscount;

    private BigDecimal discountGrowthPercentage;

    private Long currentMonthOrders;

    private Long previousMonthOrders;
}