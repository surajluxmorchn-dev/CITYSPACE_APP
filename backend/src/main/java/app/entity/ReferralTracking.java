package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.ReferralStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(
    name = "referral_tracking",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_campaign_referred_user",
            columnNames = {
                "campaign_id",
                "referred_user_id"
            }
        )
    }
)
public class ReferralTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "referral_id")
    private Long referralId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "referrer_user_id", nullable = false)
    private String referrerUserId;

    @Column(name = "referred_user_id", nullable = false)
    private String referredUserId;

    @Column(name = "redemption_id", unique = true)
    private Long redemptionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "referral_status", nullable = false)
    private ReferralStatus referralStatus =
            ReferralStatus.PENDING;

    @Column(name = "reward_amount",
            precision = 19, scale = 2)
    private BigDecimal rewardAmount = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "qualified_at")
    private LocalDateTime qualifiedAt;

    @Column(name = "rewarded_at")
    private LocalDateTime rewardedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}