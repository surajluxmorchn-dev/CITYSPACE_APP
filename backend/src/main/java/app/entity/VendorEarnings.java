package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.PayoutStatus;
import app.util.VendorCategory;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_earnings")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorEarnings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "earning_id")
    private Long earningId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private VendorCategory category;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "gross_amount", precision = 12, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "commission_amount", precision = 12, scale = 2)
    private BigDecimal commissionAmount;

    @Column(name = "net_earning", precision = 12, scale = 2)
    private BigDecimal netEarning;

    @Enumerated(EnumType.STRING)
    @Column(name = "payout_status", nullable = false, length = 20)
    private PayoutStatus payoutStatus;

    @Column(name = "held_by_vendor_block", nullable = false)
    private boolean heldByVendorBlock = false;
    @Column(name = "earning_date")
    private LocalDateTime earningDate;

    @Column(name = "payout_date")
    private LocalDateTime payoutDate;

    @PrePersist
    public void beforeInsert() {

        if (earningDate == null) {
            earningDate = LocalDateTime.now();
        }

        if (payoutStatus == null) {
            payoutStatus = PayoutStatus.PENDING;
        }

        if (grossAmount != null && commissionAmount != null) {
            netEarning = grossAmount.subtract(commissionAmount);
        }
    }
    
    public boolean isHeldByVendorBlock() {
        return heldByVendorBlock;
    }

    public void setHeldByVendorBlock(boolean heldByVendorBlock) {
        this.heldByVendorBlock = heldByVendorBlock;
    }
}