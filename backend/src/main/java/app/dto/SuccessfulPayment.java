package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class SuccessfulPayment {

    private LocalDateTime paymentDate;

    private String transactionId;

    private String orderId;

    private String customerName;

    private String paymentType;

    private BigDecimal amount;

    private String paymentStatus;
}