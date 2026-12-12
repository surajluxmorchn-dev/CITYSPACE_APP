package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CouponAdminResponse {

    // Coupon and Campaign ID

    private String couponId;
    private Long campaignId;

    // Category and Vendor Details

    private String categoryId;
    private String vendorId;

    // Coupon Details

    private String couponCode;
    private String couponName;
    private String couponType;
    private String companyName;
    private String description;

    // Coupon Image and Display

    private String image;
    private String discountDisplay;

    // Discount Details

    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal minimumBookingAmount;
    private BigDecimal maximumDiscount;

    // Validity Details

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    // Usage Details

    private Integer usageLimit;
    private Integer totalUsage;
    private Integer remainingUsage;

    // Status and Applicability

    private String couponStatus;
    private String applicability;
    private Boolean enabled;

    // Audit Details

    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}