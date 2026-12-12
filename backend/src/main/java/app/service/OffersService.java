package app.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import app.dto.*;
import app.util.*;

public interface OffersService {
    DiscountOfferResponseDTO createDiscountOffer(DiscountOfferRequestDTO request, String adminId);
    DiscountOfferResponseDTO updateDiscountOffer(Long id, DiscountOfferRequestDTO request, String adminId);
    DiscountOfferResponseDTO getDiscountOffer(Long id);
    PaginationResponseDTO<DiscountOfferResponseDTO> getDiscountOffers(CampaignFilterDTO filter);
    DiscountOfferSummaryDTO getDiscountOfferSummary();
    void updateDiscountOfferStatus(Long id, CampaignStatusRequestDTO request, String adminId);
    void archiveDiscountOffer(Long id, String adminId);

    PromoCodeResponseDTO createPromoCode(PromoCodeRequestDTO request, String adminId);
    PromoCodeResponseDTO updatePromoCode(Long id, PromoCodeRequestDTO request, String adminId);
    PromoCodeResponseDTO getPromoCode(Long id);
    PaginationResponseDTO<PromoCodeResponseDTO> getPromoCodes(CampaignFilterDTO filter);
    PromoCodeSummaryDTO getPromoCodeSummary();
    void updatePromoCodeStatus(Long id, CampaignStatusRequestDTO request, String adminId);
    void archivePromoCode(Long id, String adminId);
    List<ReferralTrackingDTO> getReferrals(Long promoId);

    CouponUsageDTO getCouponUsage(Long couponId);
    CouponUsageDTO updateCouponUsageLimits(Long couponId, CouponUsageLimitRequestDTO request, String adminId);
    List<RedemptionResponseDTO> getCouponRedemptions(Long couponId);
    CouponValidationResponseDTO validateCoupon(CouponValidationRequestDTO request, String userId);
    RedemptionResponseDTO applyCoupon(CouponApplyRequestDTO request, String userId);
    RedemptionResponseDTO releaseCoupon(CouponReleaseRequestDTO request, String userId);
    RedemptionResponseDTO confirmPayment(Long redemptionId);
    int releaseExpiredReservations();

    OfferAnalyticsDTO getOfferAnalytics(LocalDateTime from, LocalDateTime until);
    List<CampaignPerformanceDTO> getCampaignPerformance(LocalDateTime from, LocalDateTime until, CampaignType type);
    List<RedemptionResponseDTO> getRedemptionReport(LocalDateTime from, LocalDateTime until, CampaignType type, int page, int size);
    MonthlyGrowthDTO getMonthlyGrowth(CampaignType type);
    String exportAnalytics(LocalDateTime from, LocalDateTime until, CampaignType type);
    void recordInteraction(CampaignInteractionRequestDTO request, String userId);

    List<ValidityResponseDTO> getValidityCampaigns(CampaignFilterDTO filter);
    ValiditySummaryDTO getValiditySummary();
    void updateValidity(CampaignType type, Long referenceId, ValidityRequestDTO request, String adminId);
    int refreshValidity();
    List<CampaignStatusHistoryDTO> getStatusHistory(Long campaignId);

    // Implement against existing CitySpace booking/payment/event services.
    // Every lock/write must participate in the same database transaction.
    interface BookingGateway {
        void requireAdmin(String adminId);
        void requireEvent(String eventId);
        BookingSnapshot lockBooking(String bookingId);
        void requireReferralEligibility(Long campaignId, String userId);
        void reserveDiscount(String bookingId, Long redemptionId, BigDecimal discount);
        void releaseDiscount(String bookingId, Long redemptionId);
        void verifySuccessfulPayment(String bookingId, Long redemptionId, BigDecimal payable);
        void recordSuccessfulReferral(Long campaignId, String userId, Long redemptionId);
    }

    record BookingSnapshot(String bookingId, String userId, String eventId,
            String vendorId, BigDecimal eligibleAmount, boolean eligibleForDiscount) {}
}
