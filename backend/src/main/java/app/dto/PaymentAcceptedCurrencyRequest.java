package app.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class PaymentAcceptedCurrencyRequest {

    @NotBlank(message = "Currency code is required")
    @Pattern(
        regexp = "^[A-Z]{3}$",
        message = "Currency code must contain exactly three uppercase letters"
    )
    private String currencyCode;

    @NotBlank(message = "Currency name is required")
    @Size(
        min = 2,
        max = 50,
        message = "Currency name must be between 2 and 50 characters"
    )
    private String currencyName;

    @NotBlank(message = "Currency symbol is required")
    @Size(
        max = 10,
        message = "Currency symbol cannot exceed 10 characters"
    )
    private String currencySymbol;

    @NotNull(message = "Exchange rate is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Exchange rate must be greater than zero")
    @Digits(integer = 10, fraction = 8,
            message = "Exchange rate must support up to 10 integer digits and 8 decimal places")
    private BigDecimal exchangeRate;

    @NotNull(message = "Currency status is required")
    private Boolean status;
}