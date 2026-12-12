package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentAcceptedCurrencyResponse {

    private Long currencyId;

    private String currencyCode;

    private String currencyName;

    private String currencySymbol;

    private BigDecimal exchangeRate;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}