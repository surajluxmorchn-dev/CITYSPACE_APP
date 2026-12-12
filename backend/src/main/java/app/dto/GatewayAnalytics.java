package app.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GatewayAnalytics {

    private String paymentGateway;

    private Long transactionCount;

    private BigDecimal totalAmount;

    private BigDecimal percentage;
}