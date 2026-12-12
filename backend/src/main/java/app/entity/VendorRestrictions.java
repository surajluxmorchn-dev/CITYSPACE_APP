
package app.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import app.util.VendorCategory;
import app.util.VendorStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_restrictions")
@IdClass(VendorRestrictions.VendorRestrictionsId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorRestrictions {

    // ==========================================
    // PRIMARY KEY - VENDOR ID
    // ==========================================

    @Id
    @Column(
            name = "vendor_id",
            nullable = false,
            length = 50
    )
    private String vendorId;

    // ==========================================
    // PRIMARY KEY - CATEGORY
    // ==========================================

    @Id
    @Enumerated(EnumType.STRING)
    @Column(
            name = "category",
            nullable = false,
            length = 30
    )
    private VendorCategory category;

    // ==========================================
    // STOP NEW BOOKINGS
    // ==========================================

    @Column(
            name = "stop_new_booking",
            nullable = false,
            columnDefinition = "BOOLEAN DEFAULT FALSE"
    )
    private boolean stopNewBooking = false;

    // ==========================================
    // HOLD PENDING PAYOUTS
    // ==========================================

    @Column(
            name = "hold_pending_payouts",
            nullable = false,
            columnDefinition = "BOOLEAN DEFAULT FALSE"
    )
    private boolean holdPendingPayouts = false;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "vendor_status",
            nullable = false,
            length = 20,
            columnDefinition = "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
    )
    private VendorStatus vendorStatus = VendorStatus.ACTIVE;

    // ==========================================
    // UPDATED DATE AND TIME
    // ==========================================

    @Column(
            name = "updated_at",
            nullable = false,
            insertable = false,
            updatable = false,
            columnDefinition =
                    "DATETIME DEFAULT CURRENT_TIMESTAMP "
                    + "ON UPDATE CURRENT_TIMESTAMP"
    )
    private LocalDateTime updatedAt;

    // ==========================================
    // COMPOSITE PRIMARY KEY
    // ==========================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VendorRestrictionsId
            implements Serializable {

        private static final long serialVersionUID = 1L;

        private String vendorId;

        private VendorCategory category;
    }
}
