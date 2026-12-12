package app.service;

import java.time.LocalDate;
import java.util.List;

import app.dto.CouponAdminResponse;
import app.dto.CouponCheckResponse;
import app.dto.CouponRequest;
import app.dto.CouponSummaryResponse;

public interface CouponManagementService {

    String createCoupon(CouponRequest request);

    List<CouponAdminResponse> getAllCoupons(
            String search,
            String couponCode,
            String couponName,
            String couponType,
            String couponStatus,
            String discountType,
            LocalDate fromDate,
            LocalDate toDate
    );

    CouponAdminResponse getCouponsById(String couponId);

    CouponAdminResponse updateCoupon(
            String couponId,
            CouponRequest request
    );

    String updateCouponStatus(
            String couponId,
            String status
    );

    boolean deleteCoupon(
            String couponId,
            String adminId
    );

    CouponSummaryResponse getCouponSummary();

    CouponCheckResponse checkCouponCode(String couponCode);

    String generateCouponCode(int length);
}