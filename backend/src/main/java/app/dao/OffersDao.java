package app.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import app.entity.*;
import app.util.*;

public interface OffersDao {

    // EXISTING COUPON SUPPORT (usage and validity only)

    Optional<Coupon> findCouponById(Long id);

    List<Coupon> findAllCoupons();

    Optional<Coupon> findCouponByCode(String code);

    int updateCouponStatus(Long id, CampaignStatus status, boolean enabled, String adminId, LocalDateTime now);

    int updateCouponValidity(Long id, LocalDateTime from, LocalDateTime until, String adminId, LocalDateTime now);

    Optional<Coupon> lockCoupon(Long id);

    int refreshCouponValidity(LocalDateTime now);

    // DISCOUNT OFFERS MANAGEMENT
    Long createDiscountOffer(DiscountOffer value);

    Optional<DiscountOffer> findDiscountOfferById(Long id);

    int updateDiscountOffer(DiscountOffer value);

    List<DiscountOffer> findAllDiscountOffers();

    Optional<DiscountOffer> findDiscountOfferByCode(String code);

    int updateDiscountOfferStatus(
            Long id,
            CampaignStatus status,
            boolean enabled,
            String adminId,
            LocalDateTime now
        );

    int archiveDiscountOffer(Long id, String adminId, LocalDateTime now);

    int updateDiscountOfferValidity(
            Long id,
            LocalDateTime from,
            LocalDateTime until,
            String adminId,
            LocalDateTime now
        );

    List<DiscountOffer> searchDiscountOffers(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId,
            String sort,
            boolean descending,
            int page,
            int size
        );

    long countDiscountOffers(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId
        );

    Optional<DiscountOffer> lockDiscountOffer(Long id);

    int refreshDiscountOfferValidity(LocalDateTime now);

    // PROMO CODE MANAGEMENT
    Long createPromoCode(PromoCode value);

    Optional<PromoCode> findPromoCodeById(Long id);

    int updatePromoCode(PromoCode value);

    List<PromoCode> findAllPromoCodes();

    Optional<PromoCode> findPromoCodeByCode(String code);

    int updatePromoCodeStatus(Long id, CampaignStatus status, boolean enabled, String adminId, LocalDateTime now);

    int archivePromoCode(Long id, String adminId, LocalDateTime now);

    int updatePromoCodeValidity(
            Long id,
            LocalDateTime from,
            LocalDateTime until,
            String adminId,
            LocalDateTime now
        );

    List<PromoCode> searchPromoCodes(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId,
            String sort,
            boolean descending,
            int page,
            int size
        );

    long countPromoCodes(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId
        );

    Optional<PromoCode> lockPromoCode(Long id);

    int refreshPromoCodeValidity(LocalDateTime now);

    // CAMPAIGN REGISTRY
    Long createCampaignCode(CampaignCode value);

    Optional<CampaignCode> findCampaignCodeById(Long id);

    // USAGE LIMIT MANAGEMENT
    Long createCampaignUsageLimit(CampaignUsageLimit value);

    Optional<CampaignUsageLimit> findCampaignUsageLimitById(Long id);

    List<CampaignUsageLimit> findCampaignUsageLimitsByCampaignId(Long campaignId);

    // EVENT APPLICABILITY
    Long createCampaignEvent(CampaignEvent value);

    Optional<CampaignEvent> findCampaignEventById(Long id);

    List<CampaignEvent> findCampaignEventsByCampaignId(Long campaignId);

    int deleteCampaignEventsByCampaignId(Long campaignId);

    // VENDOR APPLICABILITY
    Long createCampaignVendor(CampaignVendor value);

    Optional<CampaignVendor> findCampaignVendorById(Long id);

    List<CampaignVendor> findCampaignVendorsByCampaignId(Long campaignId);

    int deleteCampaignVendorsByCampaignId(Long campaignId);

    // REDEMPTION TRACKING
    Long createCampaignRedemption(CampaignRedemption value);

    Optional<CampaignRedemption> findCampaignRedemptionById(Long id);

    List<CampaignRedemption> findCampaignRedemptionsByCampaignId(Long campaignId);

    // STATUS HISTORY
    Long createCampaignStatusHistory(CampaignStatusHistory value);

    Optional<CampaignStatusHistory> findCampaignStatusHistoryById(Long id);

    List<CampaignStatusHistory> findCampaignStatusHistorysByCampaignId(Long campaignId);

    // REFERRAL TRACKING
    Long createReferralTracking(ReferralTracking value);

    Optional<ReferralTracking> findReferralTrackingById(Long id);

    List<ReferralTracking> findReferralTrackingsByCampaignId(Long campaignId);

    // CAMPAIGN INTERACTIONS
    Long createCampaignInteraction(CampaignInteraction value);

    Optional<CampaignInteraction> findCampaignInteractionById(Long id);

    List<CampaignInteraction> findCampaignInteractionsByCampaignId(Long campaignId);

    // CAMPAIGN LOOKUP AND LOCKING
    Optional<CampaignCode> findCampaignByCode(String code);

    Optional<CampaignCode> findCampaignByReference(CampaignType type, Long referenceId);

    Optional<CampaignCode> lockCampaign(Long campaignId);

    // USAGE UPDATES AND REDEMPTION OPERATIONS
    int updateCampaignUsageLimit(CampaignUsageLimit value);

    long countSuccessfulRedemptions(Long campaignId);

    long countOccupiedRedemptions(Long campaignId, LocalDateTime now);

    long countOccupiedByUserRedemptions(Long campaignId, String userId, LocalDateTime now);

    Optional<CampaignRedemption> findRedemptionByBooking(Long campaignId, String bookingId);

    int confirmRedemption(Long id, LocalDateTime now);

    int releaseRedemption(Long id, RedemptionStatus status, LocalDateTime now);

    List<CampaignRedemption> findExpiredReservations(LocalDateTime now, int limit);

    int retryRedemption(CampaignRedemption value);

    int updateReferralStatus(ReferralTracking value, ReferralStatus expected);

    // DASHBOARD SUMMARY AND ANALYTICS

    Map<String, Object> getDiscountOfferSummary(LocalDateTime now);

    Map<String, Object> getPromoCodeSummary(LocalDateTime now);

    Map<String, Object> getAnalyticsSummary(LocalDateTime from, LocalDateTime until, LocalDateTime now);

    List<Map<String, Object>> getCampaignPerformance(LocalDateTime from, LocalDateTime until, CampaignType type);

    List<CampaignRedemption> getRedemptionReport(
            LocalDateTime from,
            LocalDateTime until,
            CampaignType type,
            int page,
            int size
        );

    Map<String, Object> getMonthlyMetrics(LocalDateTime from, LocalDateTime until, CampaignType type);

    long countCampaignsCreated(CampaignType type, LocalDateTime from, LocalDateTime until);

    // VALIDITY MANAGEMENT
    List<Map<String, Object>> findValidityCampaigns(
            CampaignType type,
            CampaignStatus status,
            LocalDateTime from,
            LocalDateTime until,
            int page,
            int size
        );

    List<Map<String, Object>> getValiditySummary();
}
