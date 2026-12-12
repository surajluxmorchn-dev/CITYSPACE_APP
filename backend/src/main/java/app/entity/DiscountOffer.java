package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.ApplicabilityType;
import app.util.CampaignStatus;
import app.util.DiscountType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "discount_offers")
public class DiscountOffer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "offer_id")
	private Long offerId;

	@Column(name = "offer_name", nullable = false)
	private String offerName;

	@Column(name = "offer_code", nullable = false, unique = true, length = 50)
	private String offerCode;

	@Column(name = "description", length = 1000)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "discount_type", nullable = false)
	private DiscountType discountType;

	@Column(name = "discount_value", nullable = false, precision = 19, scale = 2)
	private BigDecimal discountValue;

	@Column(name = "valid_from", nullable = false)
	private LocalDateTime validFrom;

	@Column(name = "valid_until", nullable = false)
	private LocalDateTime validUntil;

	@Enumerated(EnumType.STRING)
	@Column(name = "applicability", nullable = false)
	private ApplicabilityType applicability = ApplicabilityType.ALL_EVENTS;

	@Enumerated(EnumType.STRING)
	@Column(name = "offer_status", nullable = false)
	private CampaignStatus offerStatus = CampaignStatus.SCHEDULED;

	@Column(name = "enabled", nullable = false)
	private Boolean enabled = true;

	@Column(name = "archived_at")
	private LocalDateTime archivedAt;

	@Column(name = "created_by", nullable = false)
	private String createdBy;

	@Column(name = "updated_by")
	private String updatedBy;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}