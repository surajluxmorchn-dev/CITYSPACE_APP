package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.util.ApplicabilityType;
import app.util.DiscountType;
import app.util.PromoCampaignType;

import jakarta.validation.constraints.*;
import jakarta.validation.groups.Default;

import lombok.Data;

@Data
public class PromoCodeRequestDTO {

    public interface AdminValidation extends Default {
    }

    @NotBlank(message = "Promo code is required")
    @Pattern(
        regexp = "^[A-Za-z0-9_-]{3,50}$",
        message = "Invalid promo code format"
    )
    private String promoCode;

    // CUSTOMER BOOKING FIELD

    @DecimalMin(
        value = "0.01",
        message = "Ticket subtotal must be greater than zero"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal ticketSubtotal;

    // ADMIN CAMPAIGN FIELDS

    @NotBlank(
        message = "Campaign name is required",
        groups = AdminValidation.class
    )
    @Size(max = 255)
    private String campaignName;

    @NotNull(
        message = "Campaign type is required",
        groups = AdminValidation.class
    )
    private PromoCampaignType campaignType;

    @Size(max = 1000)
    private String description;

    @NotNull(
        message = "Discount type is required",
        groups = AdminValidation.class
    )
    private DiscountType discountType;

    @NotNull(
        message = "Discount value is required",
        groups = AdminValidation.class
    )
    @DecimalMin(
        value = "0.01",
        message = "Discount value must be greater than zero"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal discountValue;

    @NotNull(
        message = "Start date is required",
        groups = AdminValidation.class
    )
    private LocalDateTime validFrom;

    @NotNull(
        message = "Expiry date is required",
        groups = AdminValidation.class
    )
    @Future(message = "Expiry date must be in the future")
    private LocalDateTime validUntil;

    @Min(
        value = 1,
        message = "Usage limit must be at least 1"
    )
    private Integer usageLimit;

    @Min(
        value = 1,
        message = "Per-user limit must be at least 1"
    )
    private Integer perUserLimit;

    @NotNull(
        message = "Minimum order value is required",
        groups = AdminValidation.class
    )
    @DecimalMin(
        value = "0.00",
        message = "Minimum order value cannot be negative"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal minimumOrderValue = BigDecimal.ZERO;

    @DecimalMin(
        value = "0.01",
        message = "Maximum discount must be greater than zero"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal maximumDiscount;

    @NotNull(
        message = "Applicability is required",
        groups = AdminValidation.class
    )
    private ApplicabilityType applicability;

    private List<@NotBlank @Size(max = 255) String>
            applicableEvents = new ArrayList<>();

    @NotNull(
        message = "Enabled status is required",
        groups = AdminValidation.class
    )
    private Boolean enabled = true;

    // DISCOUNT VALIDATION

    @JsonIgnore
    @AssertTrue(
        message = "Percentage discount cannot exceed 100%"
    )
    public boolean isDiscountValid() {

        if (discountType == null || discountValue == null) {
            return true;
        }

        return discountType != DiscountType.PERCENTAGE
                || discountValue.compareTo(
                        BigDecimal.valueOf(100)
                ) <= 0;
    }

    // VALIDITY VALIDATION

    @JsonIgnore
    @AssertTrue(
        message = "Expiry date must be after start date"
    )
    public boolean isValidityValid() {

        if (validFrom == null || validUntil == null) {
            return true;
        }

        return validUntil.isAfter(validFrom);
    }

    // EVENT APPLICABILITY VALIDATION

    @JsonIgnore
    @AssertTrue(message = "Select valid applicable events")
    public boolean isApplicabilityValid() {

        if (applicability == null) {
            return true;
        }

        boolean eventsEmpty =
                applicableEvents == null
                || applicableEvents.isEmpty();

        return switch (applicability) {

            case ALL_EVENTS -> eventsEmpty;

            case SPECIFIC_EVENTS -> !eventsEmpty;

            case SPECIFIC_VENDORS -> false;
        };
    }

    // USAGE LIMIT VALIDATION

    @JsonIgnore
    @AssertTrue(
        message = "Per-user limit cannot exceed usage limit"
    )
    public boolean isUsageLimitValid() {

        return usageLimit == null
                || perUserLimit == null
                || perUserLimit <= usageLimit;
    }
}