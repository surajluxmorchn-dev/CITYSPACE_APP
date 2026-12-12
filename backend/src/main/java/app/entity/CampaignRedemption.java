package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.RedemptionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(
    name = "campaign_redemptions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_campaign_booking",
            columnNames = {
                "campaign_id",
                "booking_id"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_redemption_user_status",
            columnList = "campaign_id,user_id,redemption_status"
        ),
        @Index(
            name = "idx_redemption_date",
            columnList = "redemption_status,redeemed_at"
        )
    }
)
public class CampaignRedemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "redemption_id")
    private Long redemptionId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "booking_id", nullable = false)
    private String bookingId;

    @Column(name = "event_id")
    private String eventId;

    @Column(name = "vendor_id", length = 50)
    private String vendorId;

    @Column(name = "eligible_order_amount",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal eligibleOrderAmount;

    @Column(name = "discount_amount",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "payable_amount",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal payableAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "redemption_status", nullable = false)
    private RedemptionStatus redemptionStatus =
            RedemptionStatus.RESERVED;

    @Column(name = "reserved_at", nullable = false)
    private LocalDateTime reservedAt;

    @Column(name = "reservation_expires_at")
    private LocalDateTime reservationExpiresAt;

    @Column(name = "redeemed_at")
    private LocalDateTime redeemedAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}