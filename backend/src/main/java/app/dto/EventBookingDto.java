package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventBookingDto {

    private String bookingId;
    private String userId;
    private String vendorId;
    private String eventId;

    private String bookingDate;
    private Integer numberOfTickets;
    private BigDecimal amount;
    private String status;

    private String slotId;
    private String ticketCategoryId;
    private String ticketTier;
    private BigDecimal ticketPrice;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String customerName;
    private String eventName;
    private String eventDate;
    private String details;
}