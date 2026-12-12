package app.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import app.entity.Coupon;
import app.dto.CouponSummaryResponse;

public interface CouponDao {

    int createCoupon(Coupon coupon);

    List<Coupon> getAllCoupons(
            String search,
            String couponCode,
            String couponName,
            String couponType,
            String couponStatus,
            String discountType,
            LocalDate fromDate,
            LocalDate toDate
    );

    Coupon getCouponById(String couponId);

    boolean updateCoupon(
            String couponId,
            Coupon coupon
    );

    boolean updateCouponStatus(
            String couponId,
            String status
    );

    boolean deleteCoupon(
            String couponId,
            String adminId,
            LocalDateTime now
    );

    CouponSummaryResponse getCouponSummary();

    int countCouponCode(String couponCode);

    List<String> getCouponStatusesByCode(
            String couponCode
    );
}