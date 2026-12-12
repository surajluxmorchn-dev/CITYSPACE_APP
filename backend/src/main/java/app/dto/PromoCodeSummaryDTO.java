package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PromoCodeSummaryDTO {

    private Long totalPromoCodes;

    private Long activeCodes;

    private Long inactiveCodes;

    private Long expiredCodes;

    private Long marketingCampaigns;

    private Long referralCampaigns;

    private Long totalRedemptions;

    private BigDecimal totalDiscountGiven;
}