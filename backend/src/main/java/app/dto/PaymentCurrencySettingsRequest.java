package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Data;

@Data
public class PaymentCurrencySettingsRequest {

    @NotBlank(message = "Primary currency is required")
    @Pattern(
        regexp = "^[A-Z]{3}$",
        message = "Primary currency must be a valid 3-letter uppercase currency code"
    )
    private String primaryCurrency;

    @NotNull(message = "Automatic currency conversion setting is required")
    private Boolean autoConvertCheckoutPrices;
}