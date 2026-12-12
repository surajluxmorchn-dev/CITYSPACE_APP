package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class TransactionResponse {

    private String paymentId;

    private String transactionId;

    private String bookingId;

    private String customerName;

    private String customerEmail;

    private String paymentGateway;

    private String paymentType;

    private BigDecimal amount;

    private String paymentStatus;

    private LocalDateTime paymentDate;
}