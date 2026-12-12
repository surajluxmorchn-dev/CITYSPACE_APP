
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @Column(name = "booking_id")
    private String bookingId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "id")
    private String id;

    @Column(name = "vendor_id")
    private String vendorId;

    @Column(name = "booking_date")
    private String bookingDate;

    @Column(name = "slot_id")
    private String slotId;

    @Column(name = "ticket_category_id")
    private String ticketCategoryId;

    @Column(name = "number_of_guests")
    private int numberOfGuests;

    @Column(name = "booking_status")
    private String bookingStatus;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;
    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "attendee_name")
    private String attendeeName;

    @Column(name = "attendee_email")
    private String attendeeEmail;

    @Column(name = "attendee_phone")
    private String attendeePhone;

    @Column(name = "special_requests")
    private String specialRequests;

    @Column(name = "promo_code")
    private String promoCode;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "payment_app")
    private String paymentApp;

    @Column(name = "upi_id")
    private String upiId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;
}
