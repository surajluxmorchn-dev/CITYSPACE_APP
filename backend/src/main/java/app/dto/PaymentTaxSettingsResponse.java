package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentTaxSettingsResponse {

    private Long settingsId;

    private Boolean automaticTaxCalculation;

    private Boolean includeTaxInPrices;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}