package app.dto;

import java.time.LocalDateTime;

import app.util.CampaignStatus;
import app.util.CampaignType;
import app.util.DiscountType;

import lombok.Data;

@Data
public class ValidityResponseDTO {

    private Long campaignId;

    private String campaignName;

    private CampaignType campaignType;

    private DiscountType discountType;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    private CampaignStatus campaignStatus;

    private Long remainingDays;

    private Boolean enabled;

    private Boolean expired;

    private Boolean scheduled;

    private LocalDateTime createdAt;
}