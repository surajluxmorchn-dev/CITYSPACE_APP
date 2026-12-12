package app.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import app.dto.*;
import app.util.*;

public interface CouponUsageService {

    CouponUsageDTO getCouponUsage(Long couponId);

    CouponUsageDTO updateCouponUsageLimits(Long couponId, CouponUsageLimitRequestDTO request, String adminId);

    List<RedemptionResponseDTO> getCouponRedemptions(Long couponId);

    CouponValidationResponseDTO validateCoupon(CouponValidationRequestDTO request, String userId);

    RedemptionResponseDTO applyCoupon(CouponApplyRequestDTO request, String userId);

    RedemptionResponseDTO releaseCoupon(CouponReleaseRequestDTO request, String userId);

    RedemptionResponseDTO confirmPayment(Long redemptionId);

    int releaseExpiredReservations();
}
