package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CouponUpdateRequest {

    @NotBlank(message = "Coupon name is mandatory")
    @Size(max = 255)
    private String couponName;

    @Size(max = 255)
    private String companyName;

    @Size(max = 255)
    private String description;

    @NotBlank(message = "Discount type is mandatory")
    private String discountType;

    @NotNull(message = "Discount value is mandatory")
    @DecimalMin(value = "0.01",
            message = "Discount value must be greater than zero")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal discountValue;

    @NotNull(message = "Valid from date is mandatory")
    private LocalDateTime validFrom;

    @NotNull(message = "Valid until date is mandatory")
    @FutureOrPresent(message = "Valid until cannot be in the past")
    private LocalDateTime validUntil;

    @Min(value = 1, message = "Usage limit must be at least 1")
    private Integer usageLimit;

    @NotBlank(message = "Applicability is mandatory")
    private String applicability;
}