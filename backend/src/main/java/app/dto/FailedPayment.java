package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class FailedPayment {

    private String paymentId;
    private String transactionId;
    private String orderId;

    private String customerName;

    private LocalDateTime paymentDate;

    private String paymentType;

    private BigDecimal amount;

    private String paymentStatus;

    private String errorCode;
    private String errorDescription;

    private Boolean recoverable;

    private String recommendedNextStep;
}