package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "event_booking")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EventBooking {
    @Id
    @Column(name = "booking_id")
    private String bookingId;
    private String userId;
    private String vendorId;

    @Column(nullable = false)
    private String eventId;
    private String bookingDate;
    
    private String slotId;

    @Column(name = "slot_time")
    private String slotTime;

    private String ticketCategoryId;
    private String ticketTier;
   
    private Integer numberOfTickets;

    @Column(precision = 12, scale = 2)
    private BigDecimal ticketPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    private String status;

    @Transient
    private String customerName;

    @Transient
    private String attendeeName;
    private String attendeeEmail;
    private String attendeePhone;
    private String specialRequests;
    private String promoCode;
    private String paymentMethod;
    private String paymentApp;
    private String upiId;
    private String paymentStatus;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String eventName;
    private String categoryName;
    private String eventLocation;
    private String eventImages;
    
    @Transient
    private String eventDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
