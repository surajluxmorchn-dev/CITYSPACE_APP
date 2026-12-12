package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import app.util.ApplicabilityType;
import app.util.CampaignStatus;
import app.util.DiscountType;
import lombok.Data;

@Data
public class DiscountOfferResponseDTO {

    private Long offerId;

    private Long campaignId;

    private String offerName;

    private String offerCode;

    private String description;

    private DiscountType discountType;

    private BigDecimal discountValue;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    private ApplicabilityType applicability;

    private List<String> applicableEvents;

    private CampaignStatus offerStatus;

    private Integer globalLimit;

    private Integer perUserLimit;

    private BigDecimal minimumOrderValue;

    private BigDecimal maximumDiscount;

    private Long totalRedemptions;

    private Long reservedUsage;

    private Long remainingUsage;

    private Boolean enabled;

    private Boolean expired;

    private Boolean unlimitedUsage;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime archivedAt;
}