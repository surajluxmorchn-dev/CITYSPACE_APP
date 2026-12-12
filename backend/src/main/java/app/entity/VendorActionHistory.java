package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.BlockReason;
import app.util.VendorActionType;
import app.util.VendorCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_action_history")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorActionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private VendorCategory category;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 20)
    private VendorActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", length = 50)
    private BlockReason reason;

    @Column(name = "internal_notes", length = 1000)
    private String internalNotes;

    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;

    @Column(name = "block_start_date")
    private LocalDateTime blockStartDate;

    @Column(name = "block_end_date")
    private LocalDateTime blockEndDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "payout_amount", precision = 15, scale = 2)
    private BigDecimal payoutAmount;

    @PrePersist
    public void beforeInsert() {

        LocalDateTime now = LocalDateTime.now();

        if (actionDate == null) {
            actionDate = now;
        }

        if (createdAt == null) {
            createdAt = now;
        }
    }
}