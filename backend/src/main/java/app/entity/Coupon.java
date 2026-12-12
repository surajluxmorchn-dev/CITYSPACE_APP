package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import app.util.CampaignStatus;
import app.util.CouponType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "coupon")
public class Coupon {

    // PRIMARY KEY

    @Id
    @Column(name = "coupon_id")
    private String couponId;

    @Column(name = "campaign_id")
    private Long campaignId;

    // CATEGORY AND VENDOR DETAILS

    @Column(name = "category_id")
    private String categoryId;

    @Column(name = "vendor_id")
    private String vendorId;

    // COUPON DETAILS

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_type")
    private CouponType couponType;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "description")
    private String description;

    @Column(name = "coupon_code")
    private String couponCode;

    @Column(name = "image")
    private String image;

    @Column(name = "discount_display")
    private String discountDisplay;

    // DISCOUNT DETAILS

    @Column(name = "discount_type")
    private String discountType;

    @Column(name = "discount_value")
    private BigDecimal discountValue;

    @Column(name = "minimum_booking_amount")
    private BigDecimal minimumBookingAmount;

    @Column(name = "maximum_discount")
    private BigDecimal maximumDiscount;

    @Column(name = "offer_type")
    private String offerType;

    // VALIDITY DETAILS

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    // USAGE DETAILS

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "total_usage")
    private Integer totalUsage = 0;

    // STATUS AND APPLICABILITY

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CampaignStatus status;

    @Column(name = "applicability")
    private String applicability;

    @Column(name = "enabled")
    private Boolean enabled;

    // AUDIT DETAILS

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    // ==================================================
    // COUPON NAME COMPATIBILITY METHODS
    // ==================================================

    public String getCouponName() {

        return this.name;
    }

    public void setCouponName(String couponName) {

        this.name = couponName;
    }

    // ==================================================
    // COUPON STATUS COMPATIBILITY METHODS
    // ==================================================

    public String getCouponStatus() {

        return this.status == null
                ? null
                : this.status.name();
    }

    public void setCouponStatus(String couponStatus) {

        this.status = couponStatus == null
                ? null
                : CampaignStatus.valueOf(
                        couponStatus.trim()
                                .toUpperCase(Locale.ROOT)
                );
    }

    // ==================================================
    // COUPON TYPE - ENUM GETTER AND SETTER
    // ==================================================

    public CouponType getCouponType() {

        return this.couponType;
    }

    public void setCouponType(CouponType couponType) {

        this.couponType = couponType;
    }

    // STRING COMPATIBILITY SETTER

    public void setCouponType(String couponType) {

        this.couponType = couponType == null
                ? null
                : CouponType.valueOf(
                        couponType.trim()
                                .toUpperCase(Locale.ROOT)
                );
    }

    // STRING COMPATIBILITY GETTER

    public String getCouponTypeValue() {

        return this.couponType == null
                ? null
                : this.couponType.name();
    }

    // ==================================================
    // STATUS - ENUM GETTER AND SETTER
    // ==================================================

    public CampaignStatus getStatus() {

        return this.status;
    }

    
}