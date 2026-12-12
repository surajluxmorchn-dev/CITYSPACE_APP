package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PaymentMethodAnalytics {

    private String paymentType;

    private Long totalPayments;

    private BigDecimal totalAmount;

    private BigDecimal percentage;
}