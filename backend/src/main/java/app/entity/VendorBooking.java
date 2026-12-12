package app.entity;

import java.time.LocalDateTime;

import app.util.VendorCategory;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_bookings")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private VendorCategory category;

    @Column(name = "booking_status", nullable = false, length = 20)
    private String bookingStatus;

    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate;

    @PrePersist
    public void beforeInsert() {

        if (bookingDate == null) {
            bookingDate = LocalDateTime.now();
        }
    }
}