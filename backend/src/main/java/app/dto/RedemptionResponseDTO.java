package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.CampaignType;
import app.util.RedemptionStatus;
import lombok.Data;

@Data
public class RedemptionResponseDTO {

    private Long redemptionId;

    private Long campaignId;

    private CampaignType campaignType;

    private String campaignName;

    private String couponCode;

    private String userId;

    private String bookingId;

    private String eventId;

    private String vendorId;

    private BigDecimal eligibleOrderAmount;

    private BigDecimal discountAmount;

    private BigDecimal payableAmount;

    private RedemptionStatus redemptionStatus;

    private LocalDateTime reservedAt;

    private LocalDateTime reservationExpiresAt;

    private LocalDateTime redeemedAt;

    private LocalDateTime releasedAt;

    private LocalDateTime updatedAt;
}