package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminBookingHistoryResponse {

    private String bookingId;

    private String customerName;

    private String eventName;

    private String category;

    private LocalDateTime bookingDate;

    private BigDecimal amount;

    private String bookingStatus;
}