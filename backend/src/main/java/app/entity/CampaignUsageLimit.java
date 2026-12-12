package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "campaign_usage_limits")
public class CampaignUsageLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_limit_id")
    private Long usageLimitId;

    @Column(name = "campaign_id", nullable = false,
            unique = true)
    private Long campaignId;

    @Column(name = "per_user_limit")
    private Integer perUserLimit;

    @Column(name = "global_limit")
    private Integer globalLimit;

    @Column(name = "minimum_order_value",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal minimumOrderValue =
            BigDecimal.ZERO;

    @Column(name = "maximum_discount",
            precision = 19, scale = 2)
    private BigDecimal maximumDiscount;

    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}