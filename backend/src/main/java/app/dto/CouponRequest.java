package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class CouponRequest {

    @NotBlank(message = "Coupon code is mandatory")
    @Pattern(
        regexp = "^[A-Za-z0-9]{4,20}$",
        message = "Coupon code must contain 4 to 20 letters or numbers"
    )
    private String couponCode;

    @NotBlank(message = "Coupon name is mandatory")
    @Size(
        max = 255,
        message = "Coupon name cannot exceed 255 characters"
    )
    private String couponName;

    @NotBlank(message = "Coupon type is mandatory")
    private String couponType;

    @Size(
        max = 255,
        message = "Company name cannot exceed 255 characters"
    )
    private String companyName;

    @Size(
        max = 255,
        message = "Description cannot exceed 255 characters"
    )
    private String description;

    @Pattern(
        regexp = "^(ACTIVE|EXPIRED)$",
        message = "Coupon status must be ACTIVE or EXPIRED"
    )
    private String couponStatus;

    @NotBlank(message = "Discount type is mandatory")
    private String discountType;

    @NotNull(message = "Discount value is mandatory")
    @DecimalMin(
        value = "0.01",
        message = "Discount value must be greater than zero"
    )
    @Digits(
        integer = 8,
        fraction = 2,
        message = "Discount value must contain up to 8 integer and 2 decimal digits"
    )
    private BigDecimal discountValue;

    @NotNull(message = "Valid from date is mandatory")
    private LocalDateTime validFrom;

    @NotNull(message = "Expiry date is mandatory")
    @FutureOrPresent(
        message = "Expiry date cannot be in the past"
    )
    private LocalDateTime validUntil;

    @Min(
        value = 1,
        message = "Usage limit must be greater than zero"
    )
    private Integer usageLimit;

    @NotBlank(message = "Applicability is mandatory")
    private String applicability;

    private String createdBy;

    // ==========================================
    // VALIDATE DISCOUNT PERCENTAGE
    // ==========================================

    @JsonIgnore
    @AssertTrue(
        message = "Percentage discount cannot exceed 100"
    )
    public boolean isDiscountValueValid() {

        if (discountType == null || discountValue == null) {
            return true;
        }

        if ("PERCENTAGE".equalsIgnoreCase(discountType)) {

            return discountValue.compareTo(
                    BigDecimal.valueOf(100)
            ) <= 0;
        }

        return true;
    }

    // ==========================================
    // VALIDATE COUPON VALIDITY DATES
    // ==========================================

    @JsonIgnore
    @AssertTrue(
        message = "Expiry date must be after the valid from date"
    )
    public boolean isValidityDateValid() {

        if (validFrom == null || validUntil == null) {
            return true;
        }

        return validUntil.isAfter(validFrom);
    }
}