package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.ReferralStatus;
import lombok.Data;

@Data
public class ReferralTrackingDTO {

    private Long referralId;

    private Long campaignId;

    private String campaignName;

    private String promoCode;

    private String referrerUserId;

    private String referredUserId;

    private Long redemptionId;

    private ReferralStatus referralStatus;

    private BigDecimal rewardAmount;

    private LocalDateTime createdAt;

    private LocalDateTime qualifiedAt;

    private LocalDateTime rewardedAt;

    private LocalDateTime updatedAt;
}