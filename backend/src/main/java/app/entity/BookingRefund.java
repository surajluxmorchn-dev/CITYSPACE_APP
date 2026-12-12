package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(
    name = "booking_refund",
    indexes = @Index(
        name = "idx_refund_booking_status",
        columnList = "booking_id, refund_status"
    )
)
public class BookingRefund {

    @Id
    @Column(name = "refund_id", length = 64)
    private String refundId;

    @Column(name = "booking_id", nullable = false)
    private String bookingId;

    @Column(name = "refund_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_status", nullable = false, length = 20)
    private String refundStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;
}