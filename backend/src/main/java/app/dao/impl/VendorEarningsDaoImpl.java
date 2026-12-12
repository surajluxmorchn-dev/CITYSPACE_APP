
package app.dao.impl;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorEarningsDao;
import app.dao.VendorRestrictionDao;
import app.entity.VendorEarnings;
import app.mapper.ApplicationMapper;
import app.util.PayoutStatus;
import app.util.VendorCategory;
import app.util.VendorStatus;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorEarningsDaoImpl implements VendorEarningsDao {

    private final JdbcTemplate jdbcTemplate;

    private final VendorRestrictionDao restrictionDao;

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    // ==========================================
    // CONSTRUCTOR INJECTION
    // ==========================================

    public VendorEarningsDaoImpl(
            JdbcTemplate jdbcTemplate,
            VendorRestrictionDao restrictionDao) {

        this.jdbcTemplate = jdbcTemplate;
        this.restrictionDao = restrictionDao;
    }

    // ==========================================
    // SQL QUERIES
    // ==========================================

    @Value("${vendor.earnings.insert}")
    private String insertQuery;

    @Value("${vendor.earnings.findById}")
    private String findByIdQuery;

    @Value("${vendor.earnings.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${vendor.earnings.findByPayoutStatus}")
    private String findByPayoutStatusQuery;

    @Value("${vendor.earnings.totalNet}")
    private String totalNetQuery;

    @Value("${vendor.earnings.pendingTotal}")
    private String pendingTotalQuery;

    @Value("${vendor.earnings.blockHeldTotal}")
    private String blockHeldTotalQuery;

    @Value("${vendor.earnings.holdPending}")
    private String holdPendingQuery;

    @Value("${vendor.earnings.releaseHeld}")
    private String releaseHeldQuery;

    @Value("${vendor.earnings.holdByBlock}")
    private String holdByBlockQuery;

    @Value("${vendor.earnings.releaseByUnblock}")
    private String releaseByUnblockQuery;

    @Value("${vendor.earnings.lockDiningStatus}")
    private String lockDiningStatusQuery;

    @Value("${vendor.earnings.lockEventsStatus}")
    private String lockEventsStatusQuery;

    @Value("${vendor.earnings.lockActivityStatus}")
    private String lockActivityStatusQuery;

    @Value("${vendor.earnings.lockPlayStatus}")
    private String lockPlayStatusQuery;

    @Value("${vendor.earnings.lockStoreStatus}")
    private String lockStoreStatusQuery;

    // ==========================================
    // 1. SAVE VENDOR EARNINGS
    // ==========================================

    @Override
    @Transactional
    public VendorEarnings save(VendorEarnings earnings) {

        if (earnings == null) {
            throw new IllegalArgumentException(
                    "Earnings details are required");
        }

        if (earnings.getEarningId() != null) {
            throw new IllegalArgumentException(
                    "Earnings record already has an ID");
        }

        validateVendor(
                earnings.getVendorId(),
                earnings.getCategory());

        if (earnings.getBookingId() == null
                || earnings.getBookingId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid booking ID is required");
        }

        String vendorId = earnings.getVendorId().trim();

        VendorCategory category = earnings.getCategory();

        earnings.setVendorId(vendorId);

        // VALIDATE AMOUNTS

        BigDecimal gross = earnings.getGrossAmount();

        BigDecimal commission = earnings.getCommissionAmount();

        if (gross == null || commission == null) {

            throw new IllegalArgumentException(
                    "Gross amount and commission are required");
        }

        if (gross.signum() < 0
                || commission.signum() < 0
                || commission.compareTo(gross) > 0) {

            throw new IllegalArgumentException(
                    "Invalid gross amount or commission");
        }

        // CALCULATE NET EARNING

        earnings.setNetEarning(
                gross.subtract(commission));

        // DEFAULT PAYOUT STATUS

        if (earnings.getPayoutStatus() == null) {

            earnings.setPayoutStatus(
                    PayoutStatus.PENDING);
        }

        // LOCK AND CHECK VENDOR STATUS

        VendorStatus vendorStatus =
                lockVendorStatus(vendorId, category);

        boolean vendorBlocked =
                vendorStatus == VendorStatus.BLOCKED;

        boolean payoutRestricted =
                restrictionDao.isPayoutRestricted(
                        vendorId, category);

        boolean heldByVendorBlock = false;

        // AUTOMATIC PAYMENT HOLD

        if (earnings.getPayoutStatus()
                == PayoutStatus.PENDING) {

            if (vendorBlocked) {

                earnings.setPayoutStatus(
                        PayoutStatus.HOLD);

                heldByVendorBlock = true;

            } else if (payoutRestricted) {

                earnings.setPayoutStatus(
                        PayoutStatus.HOLD);
            }
        }

        // PREVENT PAYOUT WHILE RESTRICTED

        if (earnings.getPayoutStatus()
                == PayoutStatus.PAID
                && (vendorStatus != VendorStatus.ACTIVE
                        || payoutRestricted)) {

            throw new IllegalStateException(
                    "Payout is restricted for this vendor");
        }

        // SET BLOCK HOLD FLAG

        earnings.setHeldByVendorBlock(
                heldByVendorBlock);

        // SET EARNING DATE

        if (earnings.getEarningDate() == null) {

            earnings.setEarningDate(
                    LocalDateTime.now(ZONE));
        }

        // INSERT EARNINGS

        GeneratedKeyHolder keyHolder =
                new GeneratedKeyHolder();

        int updated = jdbcTemplate.update(connection -> {

            PreparedStatement ps =
                    connection.prepareStatement(
                            insertQuery,
                            Statement.RETURN_GENERATED_KEYS);

            ps.setString(
                    1, earnings.getVendorId());

            ps.setString(
                    2, earnings.getCategory().name());

            ps.setLong(
                    3, earnings.getBookingId());

            ps.setBigDecimal(
                    4, earnings.getGrossAmount());

            ps.setBigDecimal(
                    5, earnings.getCommissionAmount());

            ps.setBigDecimal(
                    6, earnings.getNetEarning());

            ps.setString(
                    7, earnings.getPayoutStatus().name());

            ps.setTimestamp(
                    8,
                    Timestamp.valueOf(
                            earnings.getEarningDate()));

            ps.setTimestamp(
                    9,
                    earnings.getPayoutDate() == null
                            ? null
                            : Timestamp.valueOf(
                                    earnings.getPayoutDate()));

            ps.setBoolean(
                    10, earnings.isHeldByVendorBlock());

            return ps;

        }, keyHolder);

        if (updated != 1 || keyHolder.getKey() == null) {

            throw new IllegalStateException(
                    "Failed to save vendor earnings");
        }

        earnings.setEarningId(
                keyHolder.getKey().longValue());

        return earnings;
    }

    // ==========================================
    // 2. FIND EARNINGS BY ID
    // ==========================================

    @Override
    public Optional<VendorEarnings> findById(Long earningId) {

        if (earningId == null || earningId <= 0) {

            throw new IllegalArgumentException(
                    "Valid earning ID is required");
        }

        return jdbcTemplate.query(
                        findByIdQuery,
                        ApplicationMapper.EARNINGS,
                        earningId)
                .stream()
                .findFirst();
    }

    // ==========================================
    // 3. FIND EARNINGS BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorEarnings> findByVendorId(
            String vendorId) {

        validateVendorId(vendorId);

        return jdbcTemplate.query(
                findByVendorIdQuery,
                ApplicationMapper.EARNINGS,
                vendorId.trim());
    }

    // ==========================================
    // 4. FIND EARNINGS BY PAYOUT STATUS
    // ==========================================

    @Override
    public List<VendorEarnings> findByPayoutStatus(
            PayoutStatus status) {

        if (status == null) {

            throw new IllegalArgumentException(
                    "Payout status is required");
        }

        return jdbcTemplate.query(
                findByPayoutStatusQuery,
                ApplicationMapper.EARNINGS,
                status.name());
    }

    // ==========================================
    // 5. CALCULATE TOTAL NET EARNINGS
    // ==========================================

    @Override
    public BigDecimal calculateTotalNetEarnings(
            String vendorId) {

        validateVendorId(vendorId);

        BigDecimal total = jdbcTemplate.queryForObject(
                totalNetQuery,
                BigDecimal.class,
                vendorId.trim());

        return zeroIfNull(total);
    }

    // ==========================================
    // 6. CALCULATE PENDING PAYOUT AMOUNT
    // ==========================================

    @Override
    public BigDecimal calculatePendingPayoutAmount(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        BigDecimal amount = jdbcTemplate.queryForObject(
                pendingTotalQuery,
                BigDecimal.class,
                vendorId.trim(),
                category.name());

        return zeroIfNull(amount);
    }

    // ==========================================
    // 7. CALCULATE BLOCK-HELD PAYOUT AMOUNT
    // ==========================================

    @Override
    public BigDecimal calculateBlockHeldAmount(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        BigDecimal amount = jdbcTemplate.queryForObject(
                blockHeldTotalQuery,
                BigDecimal.class,
                vendorId.trim(),
                category.name());

        return zeroIfNull(amount);
    }

    // ==========================================
    // 8. MANUAL PAYMENT HOLD
    // PENDING -> HOLD
    // ==========================================

    @Override
    @Transactional
    public int holdPendingPayouts(String vendorId) {

        validateVendorId(vendorId);

        return jdbcTemplate.update(
                holdPendingQuery,
                vendorId.trim());
    }

    // ==========================================
    // 9. MANUAL PAYMENT RELEASE
    // HOLD -> PENDING
    // ==========================================

    @Override
    @Transactional
    public int releaseHeldPayouts(String vendorId) {

        validateVendorId(vendorId);

        return jdbcTemplate.update(
                releaseHeldQuery,
                vendorId.trim());
    }

    // ==========================================
    // 10. AUTOMATIC PAYMENT HOLD ON BLOCK
    // ==========================================

    @Override
    @Transactional
    public int holdPaymentsOnBlock(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        VendorStatus status =
                lockVendorStatus(vendorId, category);

        if (status != VendorStatus.BLOCKED) {

            throw new IllegalStateException(
                    "Vendor must be blocked before holding payments");
        }

        return jdbcTemplate.update(
                holdByBlockQuery,
                vendorId.trim(),
                category.name());
    }

    // ==========================================
    // 11. AUTOMATIC PAYMENT RELEASE ON UNBLOCK
    // ==========================================

    @Override
    @Transactional
    public int releasePaymentsOnUnblock(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        VendorStatus status =
                lockVendorStatus(vendorId, category);

        if (status != VendorStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Vendor must be active before releasing payments");
        }

        if (restrictionDao.isPayoutRestricted(
                vendorId.trim(), category)) {

            throw new IllegalStateException(
                    "Payout restriction is still active");
        }

        return jdbcTemplate.update(
                releaseByUnblockQuery,
                vendorId.trim(),
                category.name());
    }

    // ==========================================
    // PRIVATE METHOD: LOCK VENDOR STATUS
    // ==========================================

    private VendorStatus lockVendorStatus(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        String query = switch (category) {
            case DINING -> lockDiningStatusQuery;
            case EVENTS -> lockEventsStatusQuery;
            case ACTIVITY -> lockActivityStatusQuery;
            case PLAY -> lockPlayStatusQuery;
            case STORE -> lockStoreStatusQuery;
            case ALL -> throw new IllegalArgumentException(
                    "A specific vendor category is required");
        };

        List<String> statuses = jdbcTemplate.queryForList(
                query,
                String.class,
                vendorId.trim());

        if (statuses.isEmpty()) {

            throw new IllegalArgumentException(
                    "Vendor not found: " + vendorId);
        }

        if (statuses.size() > 1) {

            throw new IllegalStateException(
                    "Duplicate vendor records found");
        }

        return VendorStatus.valueOf(statuses.get(0));
    }

    // ==========================================
    // PRIVATE METHOD: VALIDATE VENDOR ID
    // ==========================================

    private void validateVendorId(String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {

            throw new IllegalArgumentException(
                    "Vendor ID is required");
        }
    }

    // ==========================================
    // PRIVATE METHOD: VALIDATE VENDOR CATEGORY
    // ==========================================

    private void validateVendor(
            String vendorId,
            VendorCategory category) {

        validateVendorId(vendorId);

        if (category == null) {

            throw new IllegalArgumentException(
                    "Vendor category is required");
        }

        if (category == VendorCategory.ALL) {
            throw new IllegalArgumentException(
                    "A specific vendor category is required");
        }
    }

    // ==========================================
    // PRIVATE METHOD: HANDLE NULL AMOUNT
    // ==========================================

    private BigDecimal zeroIfNull(BigDecimal amount) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }
}
