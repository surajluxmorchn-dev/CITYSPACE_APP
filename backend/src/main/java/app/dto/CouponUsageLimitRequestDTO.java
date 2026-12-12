package app.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CouponUsageLimitRequestDTO {

    @Min(
        value = 1,
        message = "Per-user limit must be at least 1"
    )
    private Integer perUserLimit;

    @Min(
        value = 1,
        message = "Global limit must be at least 1"
    )
    private Integer globalLimit;

    @NotNull(message = "Minimum order value is required")
    @DecimalMin(
        value = "0.00",
        message = "Minimum order value cannot be negative"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal minimumOrderValue;

    @DecimalMin(
        value = "0.01",
        message = "Maximum discount must be greater than zero"
    )
    @Digits(integer = 17, fraction = 2)
    private BigDecimal maximumDiscount;

    @NotNull(message = "Version is required")
    @Min(value = 0, message = "Invalid record version")
    private Long version;

    // ================= USAGE LIMIT VALIDATION =================

    @JsonIgnore
    @AssertTrue(
        message = "Per-user limit cannot exceed global limit"
    )
    public boolean isUsageLimitValid() {

        if (perUserLimit == null || globalLimit == null) {
            return true;
        }

        return perUserLimit <= globalLimit;
    }
}