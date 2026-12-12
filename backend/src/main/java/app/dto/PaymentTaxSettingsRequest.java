package app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentTaxSettingsRequest {

    @NotNull(message = "Automatic tax calculation setting is required")
    private Boolean automaticTaxCalculation;

    @NotNull(message = "Include tax in prices setting is required")
    private Boolean includeTaxInPrices;
}