package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminBookingPaymentResponse {

    private String paymentId;
    private String bookingId;
    private String userId;

    private BigDecimal amount;
    private String currency;
    private String paymentStatus;
    private String paymentType;

    private String razorpayOrderId;
    private String razorpayPaymentId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Fields used by the existing API response
    private BigDecimal bookingAmount;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String transactionId;
    private LocalDateTime paymentDate;
}