package app.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import app.entity.VendorEarnings;
import app.util.PayoutStatus;
import app.util.VendorCategory;

public interface VendorEarningsDao {

    // ==========================================
    // 1. SAVE VENDOR EARNINGS
    // ==========================================

    VendorEarnings save(VendorEarnings earnings);

    // ==========================================
    // 2. FIND EARNINGS BY ID
    // ==========================================

    Optional<VendorEarnings> findById(Long earningId);

    // ==========================================
    // 3. FIND EARNINGS BY VENDOR ID
    // ==========================================

    List<VendorEarnings> findByVendorId(String vendorId);

    // ==========================================
    // 4. FIND EARNINGS BY PAYOUT STATUS
    // ==========================================

    List<VendorEarnings> findByPayoutStatus(
            PayoutStatus status);

    // ==========================================
    // 5. CALCULATE TOTAL NET EARNINGS
    // ==========================================

    BigDecimal calculateTotalNetEarnings(
            String vendorId);

    // ==========================================
    // 6. CALCULATE PENDING PAYOUT AMOUNT
    // ==========================================

    BigDecimal calculatePendingPayoutAmount(
            String vendorId,
            VendorCategory category);

    // ==========================================
    // 7. CALCULATE BLOCK-HELD PAYOUT AMOUNT
    // ==========================================

    BigDecimal calculateBlockHeldAmount(
            String vendorId,
            VendorCategory category);

    // ==========================================
    // 8. MANUAL PAYMENT HOLD
    // ==========================================

    int holdPendingPayouts(String vendorId);

    // ==========================================
    // 9. MANUAL PAYMENT RELEASE
    // ==========================================

    int releaseHeldPayouts(String vendorId);

    // ==========================================
    // 10. AUTOMATIC PAYMENT HOLD ON VENDOR BLOCK
    // ==========================================

    int holdPaymentsOnBlock(
            String vendorId,
            VendorCategory category);

    // ==========================================
    // 11. AUTOMATIC PAYMENT UNHOLD ON VENDOR UNBLOCK
    // ==========================================

    int releasePaymentsOnUnblock(
            String vendorId,
            VendorCategory category);
}