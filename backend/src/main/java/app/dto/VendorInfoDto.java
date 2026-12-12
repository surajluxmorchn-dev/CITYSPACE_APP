package app.dto;

import java.math.BigDecimal;

import app.util.VendorCategory;
import app.util.VendorStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorInfoDto {

    // ==========================================
    // VENDOR INFORMATION
    // ==========================================

    private String vendorId;

    private VendorCategory category;

    private String vendorName;

    private String businessName;

    private String email;

    private String contactNumber;

    private String city;

    private String state;

    // ==========================================
    // VENDOR ACCOUNT STATUS
    // ==========================================

    private VendorStatus vendorStatus;

    // ==========================================
    // VENDOR PERFORMANCE
    // ==========================================

    private Long totalBookings;

    private BigDecimal totalEarnings;

    private BigDecimal averageRating;

    // ==========================================
    // PENDING PAYOUT AMOUNT
    // ==========================================

    private BigDecimal pendingPayoutAmount;

    // ==========================================
    // BLOCK / UNBLOCK RESTRICTIONS
    // ==========================================

    private boolean hideListings;

    private boolean stopNewBooking;

    private boolean holdPendingPayouts;
}