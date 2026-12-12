package app.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import app.dto.*;
import app.util.*;
import app.service.*;

/** Compatibility adapter for existing callers of OffersService. */
@Service
public class OffersServiceImpl implements OffersService {

    private final DiscountOfferService discountOfferService;
    private final PromoCodeService promoCodeService;
    private final CouponUsageService couponUsageService;
    private final OfferAnalyticsService offerAnalyticsService;
    private final OfferValidityService offerValidityService;

    public OffersServiceImpl(
            DiscountOfferService discountOfferService,
            PromoCodeService promoCodeService,
            CouponUsageService couponUsageService,
            OfferAnalyticsService offerAnalyticsService,
            OfferValidityService offerValidityService) {
        this.discountOfferService = discountOfferService;
        this.promoCodeService = promoCodeService;
        this.couponUsageService = couponUsageService;
        this.offerAnalyticsService = offerAnalyticsService;
        this.offerValidityService = offerValidityService;
    }

    @Override
    public DiscountOfferResponseDTO createDiscountOffer(DiscountOfferRequestDTO request, String adminId) {
        return discountOfferService.createDiscountOffer(request, adminId);
    }

    @Override
    public DiscountOfferResponseDTO updateDiscountOffer(Long id, DiscountOfferRequestDTO request, String adminId) {
        return discountOfferService.updateDiscountOffer(id, request, adminId);
    }

    @Override
    public DiscountOfferResponseDTO getDiscountOffer(Long id) {
        return discountOfferService.getDiscountOffer(id);
    }

    @Override
    public PaginationResponseDTO<DiscountOfferResponseDTO> getDiscountOffers(CampaignFilterDTO filter) {
        return discountOfferService.getDiscountOffers(filter);
    }

    @Override
    public DiscountOfferSummaryDTO getDiscountOfferSummary() {
        return discountOfferService.getDiscountOfferSummary();
    }

    @Override
    public void updateDiscountOfferStatus(Long id, CampaignStatusRequestDTO request, String adminId) {
        discountOfferService.updateDiscountOfferStatus(id, request, adminId);
    }

    @Override
    public void archiveDiscountOffer(Long id, String adminId) {
        discountOfferService.archiveDiscountOffer(id, adminId);
    }

    @Override
    public PromoCodeResponseDTO createPromoCode(PromoCodeRequestDTO request, String adminId) {
        return promoCodeService.createPromoCode(request, adminId);
    }

    @Override
    public PromoCodeResponseDTO updatePromoCode(Long id, PromoCodeRequestDTO request, String adminId) {
        return promoCodeService.updatePromoCode(id, request, adminId);
    }

    @Override
    public PromoCodeResponseDTO getPromoCode(Long id) {
        return promoCodeService.getPromoCode(id);
    }

    @Override
    public PaginationResponseDTO<PromoCodeResponseDTO> getPromoCodes(CampaignFilterDTO filter) {
        return promoCodeService.getPromoCodes(filter);
    }

    @Override
    public PromoCodeSummaryDTO getPromoCodeSummary() {
        return promoCodeService.getPromoCodeSummary();
    }

    @Override
    public void updatePromoCodeStatus(Long id, CampaignStatusRequestDTO request, String adminId) {
        promoCodeService.updatePromoCodeStatus(id, request, adminId);
    }

    @Override
    public void archivePromoCode(Long id, String adminId) {
        promoCodeService.archivePromoCode(id, adminId);
    }

    @Override
    public List<ReferralTrackingDTO> getReferrals(Long promoId) {
        return promoCodeService.getReferrals(promoId);
    }

    @Override
    public CouponUsageDTO getCouponUsage(Long couponId) {
        return couponUsageService.getCouponUsage(couponId);
    }

    @Override
    public CouponUsageDTO updateCouponUsageLimits(Long couponId, CouponUsageLimitRequestDTO request, String adminId) {
        return couponUsageService.updateCouponUsageLimits(couponId, request, adminId);
    }

    @Override
    public List<RedemptionResponseDTO> getCouponRedemptions(Long couponId) {
        return couponUsageService.getCouponRedemptions(couponId);
    }

    @Override
    public CouponValidationResponseDTO validateCoupon(CouponValidationRequestDTO request, String userId) {
        return couponUsageService.validateCoupon(request, userId);
    }

    @Override
    public RedemptionResponseDTO applyCoupon(CouponApplyRequestDTO request, String userId) {
        return couponUsageService.applyCoupon(request, userId);
    }

    @Override
    public RedemptionResponseDTO releaseCoupon(CouponReleaseRequestDTO request, String userId) {
        return couponUsageService.releaseCoupon(request, userId);
    }

    @Override
    public RedemptionResponseDTO confirmPayment(Long redemptionId) {
        return couponUsageService.confirmPayment(redemptionId);
    }

    @Override
    public int releaseExpiredReservations() {
        return couponUsageService.releaseExpiredReservations();
    }

    @Override
    public OfferAnalyticsDTO getOfferAnalytics(LocalDateTime from, LocalDateTime until) {
        return offerAnalyticsService.getOfferAnalytics(from, until);
    }

    @Override
    public List<CampaignPerformanceDTO> getCampaignPerformance(LocalDateTime from, LocalDateTime until, CampaignType type) {
        return offerAnalyticsService.getCampaignPerformance(from, until, type);
    }

    @Override
    public List<RedemptionResponseDTO> getRedemptionReport(LocalDateTime from, LocalDateTime until, CampaignType type, int page, int size) {
        return offerAnalyticsService.getRedemptionReport(from, until, type, page, size);
    }

    @Override
    public MonthlyGrowthDTO getMonthlyGrowth(CampaignType type) {
        return offerAnalyticsService.getMonthlyGrowth(type);
    }

    @Override
    public String exportAnalytics(LocalDateTime from, LocalDateTime until, CampaignType type) {
        return offerAnalyticsService.exportAnalytics(from, until, type);
    }

    @Override
    public void recordInteraction(CampaignInteractionRequestDTO request, String userId) {
        offerAnalyticsService.recordInteraction(request, userId);
    }

    @Override
    public List<ValidityResponseDTO> getValidityCampaigns(CampaignFilterDTO filter) {
        return offerValidityService.getValidityCampaigns(filter);
    }

    @Override
    public ValiditySummaryDTO getValiditySummary() {
        return offerValidityService.getValiditySummary();
    }

    @Override
    public void updateValidity(CampaignType type, Long referenceId, ValidityRequestDTO request, String adminId) {
        offerValidityService.updateValidity(type, referenceId, request, adminId);
    }

    @Override
    public int refreshValidity() {
        return offerValidityService.refreshValidity();
    }

    @Override
    public List<CampaignStatusHistoryDTO> getStatusHistory(Long campaignId) {
        return offerValidityService.getStatusHistory(campaignId);
    }

}
