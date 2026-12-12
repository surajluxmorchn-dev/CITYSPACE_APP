package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vendor_block_settings")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBlockSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "setting_id")
    private Long settingId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "history_id",
            nullable = false,
            unique = true
    )
    private VendorActionHistory historyId;

    @Column(name = "hide_listings", nullable = false)
    private boolean hideListings;

    @Column(name = "stop_new_booking", nullable = false)
    private boolean stopNewBooking;

    @Column(name = "hold_pending_payouts", nullable = false)
    private boolean holdPendingPayouts;

    @Column(name = "send_emails", nullable = false)
    private boolean sendEmails;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void beforeInsert() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}