package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Coupon;

@Component
public class CouponRowMapper implements RowMapper<Coupon> {

    @Override
    public Coupon mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Coupon coupon = new Coupon();

        // PRIMARY KEY

        coupon.setCouponId(
                rs.getString("coupon_id"));

        coupon.setCampaignId(
                rs.getObject("campaign_id", Long.class));

        // CATEGORY AND VENDOR DETAILS

        coupon.setCategoryId(
                rs.getString("category_id"));

        coupon.setVendorId(
                rs.getString("vendor_id"));

        // COUPON DETAILS

        coupon.setName(
                rs.getString("name"));

        coupon.setCouponType(
                rs.getString("coupon_type"));

        coupon.setCompanyName(
                rs.getString("company_name"));

        coupon.setDescription(
                rs.getString("description"));

        coupon.setCouponCode(
                rs.getString("coupon_code"));

        coupon.setImage(
                rs.getString("image"));

        coupon.setDiscountDisplay(
                rs.getString("discount_display"));

        // DISCOUNT DETAILS

        coupon.setDiscountType(
                rs.getString("discount_type"));

        coupon.setDiscountValue(
                rs.getBigDecimal("discount_value"));

        coupon.setMinimumBookingAmount(
                rs.getBigDecimal("minimum_booking_amount"));

        coupon.setMaximumDiscount(
                rs.getBigDecimal("maximum_discount"));

        coupon.setOfferType(
                rs.getString("offer_type"));

        // VALIDITY DETAILS

        coupon.setValidFrom(
                rs.getObject("valid_from", LocalDateTime.class));

        coupon.setValidUntil(
                rs.getObject("valid_until", LocalDateTime.class));

        // USAGE DETAILS

        coupon.setUsageLimit(
                rs.getObject("usage_limit", Integer.class));

        coupon.setTotalUsage(
                rs.getObject("total_usage", Integer.class));

        // STATUS AND APPLICABILITY

        coupon.setCouponStatus(
                rs.getString("status"));

        coupon.setApplicability(
                rs.getString("applicability"));

        coupon.setEnabled(
                rs.getObject("enabled", Boolean.class));

        // AUDIT DETAILS

        coupon.setCreatedAt(
                rs.getObject("created_at", LocalDateTime.class));

        coupon.setCreatedBy(
                rs.getString("created_by"));

        coupon.setUpdatedAt(
                rs.getObject("updated_at", LocalDateTime.class));

        coupon.setUpdatedBy(
                rs.getString("updated_by"));

        coupon.setArchivedAt(
                rs.getObject("archived_at", LocalDateTime.class));

        return coupon;
    }
}