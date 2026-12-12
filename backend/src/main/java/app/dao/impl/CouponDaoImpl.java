package app.dao.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.CouponDao;
import app.dto.CouponSummaryResponse;
import app.entity.Coupon;
import app.mapper.ApplicationMapper;
import app.mapper.CouponSummaryRowMapper;

@Repository
@PropertySource("classpath:sql.properties")
public class CouponDaoImpl implements CouponDao {

    private final JdbcTemplate jdbcTemplate;

    private final CouponSummaryRowMapper couponSummaryRowMapper;

    public CouponDaoImpl(
            JdbcTemplate jdbcTemplate,
            CouponSummaryRowMapper couponSummaryRowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.couponSummaryRowMapper = couponSummaryRowMapper;
    }

    @Value("${coupon.insert}")
    private String createCouponQuery;

    @Value("${couponManagement.getAll}")
    private String getAllCouponsQuery;

    @Value("${coupon.findById}")
    private String getCouponByIdQuery;

    @Value("${couponManagement.update}")
    private String updateCouponQuery;

    @Value("${couponManagement.updateStatus}")
    private String updateCouponStatusQuery;

    @Value("${coupon.archive}")
    private String deleteCouponQuery;

    @Value("${couponManagement.summary}")
    private String couponSummaryQuery;

    @Value("${couponManagement.countCode}")
    private String countCouponCodeQuery;

    @Value("${couponManagement.getStatusesByCode}")
    private String getCouponStatusesByCodeQuery;

    // ==========================================
    // CREATE COUPON
    // ==========================================

    @Override
    public int createCoupon(Coupon coupon) {

        return jdbcTemplate.update(
                createCouponQuery,

                coupon.getCouponId(),
                coupon.getCouponCode(),
                coupon.getCouponName(),
                coupon.getCouponType(),
                coupon.getCompanyName(),
                coupon.getDescription(),

                coupon.getDiscountType(),
                coupon.getDiscountValue(),

                coupon.getValidFrom(),
                coupon.getValidUntil(),

                coupon.getUsageLimit(),
                coupon.getTotalUsage(),

                coupon.getCouponStatus(),
                coupon.getApplicability(),
                coupon.getEnabled(),
                coupon.getArchivedAt(),

                coupon.getCreatedBy(),
                coupon.getUpdatedBy(),

                coupon.getCreatedAt(),
                coupon.getUpdatedAt()
        );
    }

    // ==========================================
    // GET ALL COUPONS WITH FILTERS
    // ==========================================

    @Override
    public List<Coupon> getAllCoupons(
            String search,
            String couponCode,
            String couponName,
            String couponType,
            String couponStatus,
            String discountType,
            LocalDate fromDate,
            LocalDate toDate) {

        search = normalizeFilter(search);
        couponCode = normalizeFilter(couponCode);
        couponName = normalizeFilter(couponName);
        couponType = normalizeFilter(couponType);
        couponStatus = normalizeFilter(couponStatus);
        discountType = normalizeFilter(discountType);

        LocalDateTime fromDateTime =
                fromDate == null
                        ? null
                        : fromDate.atStartOfDay();

        LocalDateTime toDateTime =
                toDate == null
                        ? null
                        : toDate.plusDays(1).atStartOfDay();

        return jdbcTemplate.query(
                getAllCouponsQuery,
                ApplicationMapper.COUPON,

                search,
                search,
                search,

                couponCode,
                couponCode,

                couponName,
                couponName,

                couponType,
                couponType,

                couponStatus,
                couponStatus,

                discountType,
                discountType,

                fromDateTime,
                fromDateTime,

                toDateTime,
                toDateTime
        );
    }

    // ==========================================
    // GET COUPON BY ID
    // ==========================================

    @Override
    public Coupon getCouponById(String couponId) {

        return jdbcTemplate.query(
                getCouponByIdQuery,
                ApplicationMapper.COUPON,
                couponId
        )
        .stream()
        .findFirst()
        .orElse(null);
    }

    // ==========================================
    // UPDATE COUPON
    // ==========================================

    @Override
    public boolean updateCoupon(
            String couponId,
            Coupon coupon) {

        int rows = jdbcTemplate.update(
                updateCouponQuery,

                coupon.getCouponCode(),
                coupon.getCouponName(),
                coupon.getCouponType(),
                coupon.getCompanyName(),
                coupon.getDescription(),

                coupon.getDiscountType(),
                coupon.getDiscountValue(),

                coupon.getValidFrom(),
                coupon.getValidUntil(),

                coupon.getUsageLimit(),
                coupon.getApplicability(),

                coupon.getCouponStatus(),
                coupon.getEnabled(),

                coupon.getUpdatedBy(),
                coupon.getUpdatedAt(),

                couponId
        );

        return rows > 0;
    }

    // ==========================================
    // UPDATE COUPON STATUS
    // ==========================================

    @Override
    public boolean updateCouponStatus(
            String couponId,
            String status) {

        boolean enabled =
                "ACTIVE".equalsIgnoreCase(status);

        int rows = jdbcTemplate.update(
                updateCouponStatusQuery,

                status,
                enabled,
                LocalDateTime.now(),
                couponId
        );

        return rows > 0;
    }

    // ==========================================
    // DELETE COUPON - SOFT DELETE
    // ==========================================

    @Override
    public boolean deleteCoupon(
            String couponId,
            String adminId,
            LocalDateTime now) {

        int rows = jdbcTemplate.update(
                deleteCouponQuery,

                now,
                now,
                adminId,
                couponId
        );

        return rows > 0;
    }

    // ==========================================
    // GET COUPON SUMMARY
    // ==========================================

    @Override
    public CouponSummaryResponse getCouponSummary() {

        return jdbcTemplate.queryForObject(
                couponSummaryQuery,
                couponSummaryRowMapper
        );
    }

    // ==========================================
    // COUNT COUPON CODE
    // ==========================================

    @Override
    public int countCouponCode(String couponCode) {

        Integer count = jdbcTemplate.queryForObject(
                countCouponCodeQuery,
                Integer.class,
                couponCode
        );

        return count == null ? 0 : count;
    }

    // ==========================================
    // GET COUPON STATUSES BY CODE
    // ==========================================

    @Override
    public List<String> getCouponStatusesByCode(
            String couponCode) {

        return jdbcTemplate.queryForList(
                getCouponStatusesByCodeQuery,
                String.class,
                couponCode
        );
    }

    // ==========================================
    // NORMALIZE FILTER VALUES
    // ==========================================

    private String normalizeFilter(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}