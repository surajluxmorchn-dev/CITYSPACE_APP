package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PaymentTaxRateResponse {

    private Long taxRateId;

    private String taxName;

    private String region;

    private BigDecimal taxRate;

    private String taxType;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}