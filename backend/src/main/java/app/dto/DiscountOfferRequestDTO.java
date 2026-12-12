package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.util.ApplicabilityType;
import app.util.DiscountType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DiscountOfferRequestDTO {

    @NotBlank(message = "Offer name is required")
    @Size(max = 255,
          message = "Offer name cannot exceed 255 characters")
    private String offerName;

    @NotBlank(message = "Offer code is required")
    @Pattern(
        regexp = "^[A-Za-z0-9_-]{3,50}$",
        message = "Invalid offer code format"
    )
    private String offerCode;

    @Size(max = 1000,
          message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Discount type is required")
    private DiscountType discountType;

    @NotNull(message = "Discount value is required")
    @DecimalMin(
        value = "0.01",
        message = "Discount value must be greater than zero"
    )
    @Digits(
        integer = 17,
        fraction = 2,
        message = "Invalid discount value format"
    )
    private BigDecimal discountValue;

    @NotNull(message = "Start date is required")
    private LocalDateTime validFrom;

    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDateTime validUntil;

    @NotNull(message = "Applicability is required")
    private ApplicabilityType applicability;

    private List<@NotBlank @Size(max = 255) String>
            applicableEvents = new ArrayList<>();

    @Min(value = 1,
         message = "Global limit must be at least 1")
    private Integer globalLimit;

    @Min(value = 1,
         message = "Per-user limit must be at least 1")
    private Integer perUserLimit;

    @NotNull(message = "Minimum order value is required")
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

    @NotNull(message = "Enabled status is required")
    private Boolean enabled = true;

    // ================= DISCOUNT VALIDATION =================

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

    // ================= DATE VALIDATION =================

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

    // ================= APPLICABILITY VALIDATION =================

    @JsonIgnore
    @AssertTrue(message = "Select valid applicable events")
    public boolean isApplicabilityValid() {

        if (applicability == null) {
            return true;
        }

        boolean eventsEmpty = applicableEvents == null
                || applicableEvents.isEmpty();

        return switch (applicability) {

            case ALL_EVENTS -> eventsEmpty;

            case SPECIFIC_EVENTS -> !eventsEmpty;

            case SPECIFIC_VENDORS -> false;
        };
    }

    // ================= USAGE LIMIT VALIDATION =================

    @JsonIgnore
    @AssertTrue(
        message = "Per-user limit cannot exceed global limit"
    )
    public boolean isUsageLimitValid() {

        return globalLimit == null
                || perUserLimit == null
                || perUserLimit <= globalLimit;
    }
}