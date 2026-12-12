package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentCurrencySettingsResponse {

    private Long settingsId;

    private String primaryCurrency;

    private Boolean autoConvertCheckoutPrices;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}