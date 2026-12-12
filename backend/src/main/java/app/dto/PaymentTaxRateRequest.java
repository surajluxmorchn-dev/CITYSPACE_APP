package app.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class PaymentTaxRateRequest {

    @NotBlank(message = "Tax name is required")
    @Size(min = 2, max = 100, message = "Tax name must be between 2 and 100 characters")
    private String taxName;

    @NotBlank(message = "Region is required")
    @Size(min = 2, max = 100, message = "Region must be between 2 and 100 characters")
    private String region;

    @NotNull(message = "Tax rate is required")
    @DecimalMin(value = "0.0", inclusive = true,
            message = "Tax rate cannot be negative")
    @DecimalMax(value = "100.0", inclusive = true,
            message = "Tax rate cannot exceed 100")
    @Digits(integer = 3, fraction = 4,
            message = "Tax rate must support up to 3 integer digits and 4 decimal places")
    private BigDecimal taxRate;

    @NotBlank(message = "Tax type is required")
    @Pattern(regexp = "^(INCLUSIVE|EXCLUSIVE)$",
            message = "Tax type must be INCLUSIVE or EXCLUSIVE")
    private String taxType;

    private Boolean status;
}