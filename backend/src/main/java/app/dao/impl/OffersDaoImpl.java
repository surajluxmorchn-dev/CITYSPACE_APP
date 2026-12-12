package app.dao.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import app.dao.OffersDao;
import app.entity.*;
import app.util.*;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class OffersDaoImpl implements OffersDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${coupon.findById}")
    private String couponFindByIdQuery;

    @Value("${coupon.findAll}")
    private String couponFindAllQuery;

    @Value("${coupon.findByCode}")
    private String couponFindByCodeQuery;

    @Value("${coupon.status}")
    private String couponStatusQuery;

    @Value("${coupon.validity}")
    private String couponValidityQuery;

    @Value("${coupon.lock}")
    private String couponLockQuery;

    @Value("${coupon.refreshValidity}")
    private String couponRefreshValidityQuery;

    @Value("${discountOffer.insert}")
    private String discountOfferInsertQuery;

    @Value("${discountOffer.findById}")
    private String discountOfferFindByIdQuery;

    @Value("${discountOffer.update}")
    private String discountOfferUpdateQuery;

    @Value("${discountOffer.findAll}")
    private String discountOfferFindAllQuery;

    @Value("${discountOffer.findByCode}")
    private String discountOfferFindByCodeQuery;

    @Value("${discountOffer.status}")
    private String discountOfferStatusQuery;

    @Value("${discountOffer.archive}")
    private String discountOfferArchiveQuery;

    @Value("${discountOffer.validity}")
    private String discountOfferValidityQuery;

    @Value("${discountOffer.search}")
    private String discountOfferSearchQuery;

    @Value("${discountOffer.searchCount}")
    private String discountOfferSearchCountQuery;

    @Value("${discountOffer.lock}")
    private String discountOfferLockQuery;

    @Value("${discountOffer.refreshValidity}")
    private String discountOfferRefreshValidityQuery;

    @Value("${promoCode.insert}")
    private String promoCodeInsertQuery;

    @Value("${promoCode.findById}")
    private String promoCodeFindByIdQuery;

    @Value("${promoCode.update}")
    private String promoCodeUpdateQuery;

    @Value("${promoCode.findAll}")
    private String promoCodeFindAllQuery;

    @Value("${promoCode.findByCode}")
    private String promoCodeFindByCodeQuery;

    @Value("${promoCode.status}")
    private String promoCodeStatusQuery;

    @Value("${promoCode.archive}")
    private String promoCodeArchiveQuery;

    @Value("${promoCode.validity}")
    private String promoCodeValidityQuery;

    @Value("${promoCode.search}")
    private String promoCodeSearchQuery;

    @Value("${promoCode.searchCount}")
    private String promoCodeSearchCountQuery;

    @Value("${promoCode.lock}")
    private String promoCodeLockQuery;

    @Value("${promoCode.refreshValidity}")
    private String promoCodeRefreshValidityQuery;

    @Value("${campaignCode.insert}")
    private String campaignCodeInsertQuery;

    @Value("${campaignCode.findById}")
    private String campaignCodeFindByIdQuery;

    @Value("${campaignUsageLimit.insert}")
    private String campaignUsageLimitInsertQuery;

    @Value("${campaignUsageLimit.findById}")
    private String campaignUsageLimitFindByIdQuery;

    @Value("${campaignUsageLimit.findByCampaignId}")
    private String campaignUsageLimitFindByCampaignIdQuery;

    @Value("${campaignEvent.insert}")
    private String campaignEventInsertQuery;

    @Value("${campaignEvent.findById}")
    private String campaignEventFindByIdQuery;

    @Value("${campaignEvent.findByCampaignId}")
    private String campaignEventFindByCampaignIdQuery;

    @Value("${campaignEvent.deleteByCampaignId}")
    private String campaignEventDeleteByCampaignIdQuery;

    @Value("${campaignVendor.insert}")
    private String campaignVendorInsertQuery;

    @Value("${campaignVendor.findById}")
    private String campaignVendorFindByIdQuery;

    @Value("${campaignVendor.findByCampaignId}")
    private String campaignVendorFindByCampaignIdQuery;

    @Value("${campaignVendor.deleteByCampaignId}")
    private String campaignVendorDeleteByCampaignIdQuery;

    @Value("${campaignRedemption.insert}")
    private String campaignRedemptionInsertQuery;

    @Value("${campaignRedemption.findById}")
    private String campaignRedemptionFindByIdQuery;

    @Value("${campaignRedemption.findByCampaignId}")
    private String campaignRedemptionFindByCampaignIdQuery;

    @Value("${campaignStatusHistory.insert}")
    private String campaignStatusHistoryInsertQuery;

    @Value("${campaignStatusHistory.findById}")
    private String campaignStatusHistoryFindByIdQuery;

    @Value("${campaignStatusHistory.findByCampaignId}")
    private String campaignStatusHistoryFindByCampaignIdQuery;

    @Value("${referralTracking.insert}")
    private String referralTrackingInsertQuery;

    @Value("${referralTracking.findById}")
    private String referralTrackingFindByIdQuery;

    @Value("${referralTracking.findByCampaignId}")
    private String referralTrackingFindByCampaignIdQuery;

    @Value("${campaignInteraction.insert}")
    private String campaignInteractionInsertQuery;

    @Value("${campaignInteraction.findById}")
    private String campaignInteractionFindByIdQuery;

    @Value("${campaignInteraction.findByCampaignId}")
    private String campaignInteractionFindByCampaignIdQuery;

    @Value("${campaignCode.findByCode}")
    private String campaignCodeFindByCodeQuery;

    @Value("${campaignCode.findByReference}")
    private String campaignCodeFindByReferenceQuery;

    @Value("${campaignCode.lock}")
    private String campaignCodeLockQuery;

    @Value("${campaignUsageLimit.update}")
    private String campaignUsageLimitUpdateQuery;

    @Value("${campaignRedemption.countSuccessful}")
    private String campaignRedemptionCountSuccessfulQuery;

    @Value("${campaignRedemption.countOccupied}")
    private String campaignRedemptionCountOccupiedQuery;

    @Value("${campaignRedemption.countOccupiedByUser}")
    private String campaignRedemptionCountOccupiedByUserQuery;

    @Value("${campaignRedemption.findByBooking}")
    private String campaignRedemptionFindByBookingQuery;

    @Value("${campaignRedemption.confirm}")
    private String campaignRedemptionConfirmQuery;

    @Value("${campaignRedemption.release}")
    private String campaignRedemptionReleaseQuery;

    @Value("${campaignRedemption.expiredReservations}")
    private String campaignRedemptionExpiredReservationsQuery;

    @Value("${campaignRedemption.retry}")
    private String campaignRedemptionRetryQuery;

    @Value("${referralTracking.updateStatus}")
    private String referralTrackingUpdateStatusQuery;

    @Value("${discountOffer.summary}")
    private String discountOfferSummaryQuery;

    @Value("${promoCode.summary}")
    private String promoCodeSummaryQuery;

    @Value("${analytics.summary}")
    private String analyticsSummaryQuery;

    @Value("${analytics.performance}")
    private String analyticsPerformanceQuery;

    @Value("${analytics.redemptions}")
    private String analyticsRedemptionsQuery;

    @Value("${analytics.monthly}")
    private String analyticsMonthlyQuery;

    @Value("${analytics.createdCount}")
    private String analyticsCreatedCountQuery;

    @Value("${validity.list}")
    private String validityListQuery;

    @Value("${validity.summary}")
    private String validitySummaryQuery;

    // EXISTING COUPON SUPPORT (usage and validity only)

    @Override
    public Optional<Coupon> findCouponById(Long id) {
        return jdbcTemplate.query(couponFindByIdQuery, ApplicationMapper.COUPON, id).stream().findFirst();
    }

    @Override
    public List<Coupon> findAllCoupons() {
        return jdbcTemplate.query(couponFindAllQuery, ApplicationMapper.COUPON);
    }

    @Override
    public Optional<Coupon> findCouponByCode(String code) {
        return jdbcTemplate.query(couponFindByCodeQuery, ApplicationMapper.COUPON, code).stream().findFirst();
    }

    @Override
    @Transactional
    public int updateCouponStatus(
            Long id,
            CampaignStatus status,
            boolean enabled,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(couponStatusQuery, status.name(), enabled, adminId, now, id);
    }

    @Override
    @Transactional
    public int updateCouponValidity(
            Long id,
            LocalDateTime from,
            LocalDateTime until,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(couponValidityQuery, from, until, adminId, now, id);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<Coupon> lockCoupon(Long id) {
        requireTransaction();
        return jdbcTemplate.query(couponLockQuery, ApplicationMapper.COUPON, id).stream().findFirst();
    }

    @Override
    @Transactional
    public int refreshCouponValidity(LocalDateTime now) {
        return jdbcTemplate.update(couponRefreshValidityQuery, now, now, now, now, now);
    }

    // DISCOUNT OFFERS MANAGEMENT
    @Override
    @Transactional
    public Long createDiscountOffer(DiscountOffer value) {
        Long id = insert(
                discountOfferInsertQuery,
                value.getOfferName(),
                value.getOfferCode(),
                value.getDescription(),
                enumName(value.getDiscountType()),
                value.getDiscountValue(),
                value.getValidFrom(),
                value.getValidUntil(),
                enumName(value.getApplicability()),
                enumName(value.getOfferStatus()),
                value.getEnabled(),
                value.getArchivedAt(),
                value.getCreatedBy(),
                value.getUpdatedBy(),
                value.getCreatedAt(),
                value.getUpdatedAt()
            );
        value.setOfferId(id);
        return id;
    }

    @Override
    public Optional<DiscountOffer> findDiscountOfferById(Long id) {
        return jdbcTemplate.query(
                discountOfferFindByIdQuery,
                ApplicationMapper.DISCOUNT_OFFER,
                id
            ).stream().findFirst();
    }

    @Override
    @Transactional
    public int updateDiscountOffer(DiscountOffer value) {
        return jdbcTemplate.update(
                discountOfferUpdateQuery,
                value.getOfferName(),
                value.getDescription(),
                enumName(value.getDiscountType()),
                value.getDiscountValue(),
                value.getValidFrom(),
                value.getValidUntil(),
                enumName(value.getApplicability()),
                value.getUpdatedBy(),
                value.getUpdatedAt(),
                value.getOfferId()
            );
    }

    @Override
    public List<DiscountOffer> findAllDiscountOffers() {
        return jdbcTemplate.query(discountOfferFindAllQuery, ApplicationMapper.DISCOUNT_OFFER);
    }

    @Override
    public Optional<DiscountOffer> findDiscountOfferByCode(String code) {
        return jdbcTemplate.query(
                discountOfferFindByCodeQuery,
                ApplicationMapper.DISCOUNT_OFFER,
                code
            ).stream().findFirst();
    }

    @Override
    @Transactional
    public int updateDiscountOfferStatus(
            Long id,
            CampaignStatus status,
            boolean enabled,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(discountOfferStatusQuery, status.name(), enabled, adminId, now, id);
    }

    @Override
    @Transactional
    public int archiveDiscountOffer(Long id, String adminId, LocalDateTime now) {
        return jdbcTemplate.update(discountOfferArchiveQuery, now, now, adminId, id);
    }

    @Override
    @Transactional
    public int updateDiscountOfferValidity(
            Long id,
            LocalDateTime from,
            LocalDateTime until,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(discountOfferValidityQuery, from, until, adminId, now, id);
    }

    @Override
    public List<DiscountOffer> searchDiscountOffers(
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
        ) {
        Object[] filters = filters(search, type, status, from, until, eventId);
        return jdbcTemplate.query(
                discountOfferSearchQuery.replace("{sort}", sortColumn(sort, "offer_id", "offer_name", "offer_code", descending)),
                ApplicationMapper.DISCOUNT_OFFER,
                pageArgs(filters, page, size)
            );
    }

    @Override
    public long countDiscountOffers(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId
        ) {
        Object[] filters = filters(search, type, status, from, until, eventId);
        return count(discountOfferSearchCountQuery, filters);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<DiscountOffer> lockDiscountOffer(Long id) {
        requireTransaction();
        return jdbcTemplate.query(
                discountOfferLockQuery,
                ApplicationMapper.DISCOUNT_OFFER,
                id
            ).stream().findFirst();
    }

    @Override
    @Transactional
    public int refreshDiscountOfferValidity(LocalDateTime now) {
        return jdbcTemplate.update(discountOfferRefreshValidityQuery, now, now, now, now, now);
    }

    // PROMO CODE MANAGEMENT
    @Override
    @Transactional
    public Long createPromoCode(PromoCode value) {
        Long id = insert(
                promoCodeInsertQuery,
                value.getPromoCode(),
                value.getCampaignName(),
                enumName(value.getCampaignType()),
                value.getDescription(),
                enumName(value.getDiscountType()),
                value.getDiscountValue(),
                value.getValidFrom(),
                value.getValidUntil(),
                enumName(value.getApplicability()),
                enumName(value.getCampaignStatus()),
                value.getEnabled(),
                value.getArchivedAt(),
                value.getCreatedBy(),
                value.getUpdatedBy(),
                value.getCreatedAt(),
                value.getUpdatedAt()
            );
        value.setPromoCodeId(id);
        return id;
    }

    @Override
    public Optional<PromoCode> findPromoCodeById(Long id) {
        return jdbcTemplate.query(promoCodeFindByIdQuery, ApplicationMapper.PROMO_CODE, id).stream().findFirst();
    }

    @Override
    @Transactional
    public int updatePromoCode(PromoCode value) {
        return jdbcTemplate.update(
                promoCodeUpdateQuery,
                value.getCampaignName(),
                enumName(value.getCampaignType()),
                value.getDescription(),
                enumName(value.getDiscountType()),
                value.getDiscountValue(),
                value.getValidFrom(),
                value.getValidUntil(),
                enumName(value.getApplicability()),
                value.getUpdatedBy(),
                value.getUpdatedAt(),
                value.getPromoCodeId()
            );
    }

    @Override
    public List<PromoCode> findAllPromoCodes() {
        return jdbcTemplate.query(promoCodeFindAllQuery, ApplicationMapper.PROMO_CODE);
    }

    @Override
    public Optional<PromoCode> findPromoCodeByCode(String code) {
        return jdbcTemplate.query(
                promoCodeFindByCodeQuery,
                ApplicationMapper.PROMO_CODE,
                code
            ).stream().findFirst();
    }

    @Override
    @Transactional
    public int updatePromoCodeStatus(
            Long id,
            CampaignStatus status,
            boolean enabled,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(promoCodeStatusQuery, status.name(), enabled, adminId, now, id);
    }

    @Override
    @Transactional
    public int archivePromoCode(Long id, String adminId, LocalDateTime now) {
        return jdbcTemplate.update(promoCodeArchiveQuery, now, now, adminId, id);
    }

    @Override
    @Transactional
    public int updatePromoCodeValidity(
            Long id,
            LocalDateTime from,
            LocalDateTime until,
            String adminId,
            LocalDateTime now
        ) {
        return jdbcTemplate.update(promoCodeValidityQuery, from, until, adminId, now, id);
    }

    @Override
    public List<PromoCode> searchPromoCodes(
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
        ) {
        Object[] filters = filters(search, type, status, from, until, eventId);
        return jdbcTemplate.query(
                promoCodeSearchQuery.replace("{sort}", sortColumn(sort, "promo_code_id", "campaign_name", "promo_code", descending)),
                ApplicationMapper.PROMO_CODE,
                pageArgs(filters, page, size)
            );
    }

    @Override
    public long countPromoCodes(
            String search,
            String type,
            String status,
            LocalDateTime from,
            LocalDateTime until,
            String eventId
        ) {
        Object[] filters = filters(search, type, status, from, until, eventId);
        return count(promoCodeSearchCountQuery, filters);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<PromoCode> lockPromoCode(Long id) {
        requireTransaction();
        return jdbcTemplate.query(promoCodeLockQuery, ApplicationMapper.PROMO_CODE, id).stream().findFirst();
    }

    @Override
    @Transactional
    public int refreshPromoCodeValidity(LocalDateTime now) {
        return jdbcTemplate.update(promoCodeRefreshValidityQuery, now, now, now, now, now);
    }

    // CAMPAIGN REGISTRY
    @Override
    @Transactional
    public Long createCampaignCode(CampaignCode value) {
        Long id = insert(
                campaignCodeInsertQuery,
                enumName(value.getCampaignType()),
                value.getReferenceId(),
                value.getCode(),
                value.getCreatedAt()
            );
        value.setCampaignId(id);
        return id;
    }

    @Override
    public Optional<CampaignCode> findCampaignCodeById(Long id) {
        return jdbcTemplate.query(
                campaignCodeFindByIdQuery,
                ApplicationMapper.CAMPAIGN_CODE,
                id
            ).stream().findFirst();
    }

    // USAGE LIMIT MANAGEMENT
    @Override
    @Transactional
    public Long createCampaignUsageLimit(CampaignUsageLimit value) {
        Long id = insert(
                campaignUsageLimitInsertQuery,
                value.getCampaignId(),
                value.getPerUserLimit(),
                value.getGlobalLimit(),
                value.getMinimumOrderValue(),
                value.getMaximumDiscount(),
                value.getVersion(),
                value.getCreatedBy(),
                value.getUpdatedBy(),
                value.getCreatedAt(),
                value.getUpdatedAt()
            );
        value.setUsageLimitId(id);
        return id;
    }

    @Override
    public Optional<CampaignUsageLimit> findCampaignUsageLimitById(Long id) {
        return jdbcTemplate.query(
                campaignUsageLimitFindByIdQuery,
                ApplicationMapper.CAMPAIGN_USAGE_LIMIT,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignUsageLimit> findCampaignUsageLimitsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignUsageLimitFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_USAGE_LIMIT,
                campaignId
            );
    }

    // EVENT APPLICABILITY
    @Override
    @Transactional
    public Long createCampaignEvent(CampaignEvent value) {
        Long id = insert(
                campaignEventInsertQuery,
                value.getCampaignId(),
                value.getEventId(),
                value.getCreatedAt()
            );
        value.setCampaignEventId(id);
        return id;
    }

    @Override
    public Optional<CampaignEvent> findCampaignEventById(Long id) {
        return jdbcTemplate.query(
                campaignEventFindByIdQuery,
                ApplicationMapper.CAMPAIGN_EVENT,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignEvent> findCampaignEventsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignEventFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_EVENT,
                campaignId
            );
    }

    @Override
    @Transactional
    public int deleteCampaignEventsByCampaignId(Long campaignId) {
        return jdbcTemplate.update(campaignEventDeleteByCampaignIdQuery, campaignId);
    }

    // VENDOR APPLICABILITY
    @Override
    @Transactional
    public Long createCampaignVendor(CampaignVendor value) {
        Long id = insert(
                campaignVendorInsertQuery,
                value.getCampaignId(),
                value.getVendorId(),
                value.getCreatedAt()
            );
        value.setCampaignVendorId(id);
        return id;
    }

    @Override
    public Optional<CampaignVendor> findCampaignVendorById(Long id) {
        return jdbcTemplate.query(
                campaignVendorFindByIdQuery,
                ApplicationMapper.CAMPAIGN_VENDOR,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignVendor> findCampaignVendorsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignVendorFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_VENDOR,
                campaignId
            );
    }

    @Override
    @Transactional
    public int deleteCampaignVendorsByCampaignId(Long campaignId) {
        return jdbcTemplate.update(campaignVendorDeleteByCampaignIdQuery, campaignId);
    }

    // REDEMPTION TRACKING
    @Override
    @Transactional
    public Long createCampaignRedemption(CampaignRedemption value) {
        Long id = insert(
                campaignRedemptionInsertQuery,
                value.getCampaignId(),
                value.getUserId(),
                value.getBookingId(),
                value.getEventId(),
                value.getVendorId(),
                value.getEligibleOrderAmount(),
                value.getDiscountAmount(),
                value.getPayableAmount(),
                enumName(value.getRedemptionStatus()),
                value.getReservedAt(),
                value.getReservationExpiresAt(),
                value.getRedeemedAt(),
                value.getReleasedAt(),
                value.getUpdatedAt()
            );
        value.setRedemptionId(id);
        return id;
    }

    @Override
    public Optional<CampaignRedemption> findCampaignRedemptionById(Long id) {
        return jdbcTemplate.query(
                campaignRedemptionFindByIdQuery,
                ApplicationMapper.CAMPAIGN_REDEMPTION,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignRedemption> findCampaignRedemptionsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignRedemptionFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_REDEMPTION,
                campaignId
            );
    }

    // STATUS HISTORY
    @Override
    @Transactional
    public Long createCampaignStatusHistory(CampaignStatusHistory value) {
        Long id = insert(
                campaignStatusHistoryInsertQuery,
                value.getCampaignId(),
                enumName(value.getPreviousStatus()),
                enumName(value.getNewStatus()),
                value.getReason(),
                value.getChangedBy(),
                value.getChangedAt()
            );
        value.setHistoryId(id);
        return id;
    }

    @Override
    public Optional<CampaignStatusHistory> findCampaignStatusHistoryById(Long id) {
        return jdbcTemplate.query(
                campaignStatusHistoryFindByIdQuery,
                ApplicationMapper.CAMPAIGN_STATUS_HISTORY,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignStatusHistory> findCampaignStatusHistorysByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignStatusHistoryFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_STATUS_HISTORY,
                campaignId
            );
    }

    // REFERRAL TRACKING
    @Override
    @Transactional
    public Long createReferralTracking(ReferralTracking value) {
        Long id = insert(
                referralTrackingInsertQuery,
                value.getCampaignId(),
                value.getReferrerUserId(),
                value.getReferredUserId(),
                value.getRedemptionId(),
                enumName(value.getReferralStatus()),
                value.getRewardAmount(),
                value.getCreatedAt(),
                value.getQualifiedAt(),
                value.getRewardedAt(),
                value.getUpdatedAt()
            );
        value.setReferralId(id);
        return id;
    }

    @Override
    public Optional<ReferralTracking> findReferralTrackingById(Long id) {
        return jdbcTemplate.query(
                referralTrackingFindByIdQuery,
                ApplicationMapper.REFERRAL_TRACKING,
                id
            ).stream().findFirst();
    }

    @Override
    public List<ReferralTracking> findReferralTrackingsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                referralTrackingFindByCampaignIdQuery,
                ApplicationMapper.REFERRAL_TRACKING,
                campaignId
            );
    }

    // CAMPAIGN INTERACTIONS
    @Override
    @Transactional
    public Long createCampaignInteraction(CampaignInteraction value) {
        Long id = insert(
                campaignInteractionInsertQuery,
                value.getCampaignId(),
                value.getUserId(),
                value.getSessionId(),
                enumName(value.getInteractionType()),
                value.getInteractedAt()
            );
        value.setInteractionId(id);
        return id;
    }

    @Override
    public Optional<CampaignInteraction> findCampaignInteractionById(Long id) {
        return jdbcTemplate.query(
                campaignInteractionFindByIdQuery,
                ApplicationMapper.CAMPAIGN_INTERACTION,
                id
            ).stream().findFirst();
    }

    @Override
    public List<CampaignInteraction> findCampaignInteractionsByCampaignId(Long campaignId) {
        return jdbcTemplate.query(
                campaignInteractionFindByCampaignIdQuery,
                ApplicationMapper.CAMPAIGN_INTERACTION,
                campaignId
            );
    }

    // CAMPAIGN LOOKUP AND LOCKING
    @Override
    public Optional<CampaignCode> findCampaignByCode(String code) {
        return jdbcTemplate.query(
                campaignCodeFindByCodeQuery,
                ApplicationMapper.CAMPAIGN_CODE,
                code
            ).stream().findFirst();
    }

    @Override
    public Optional<CampaignCode> findCampaignByReference(CampaignType type, Long referenceId) {
        return jdbcTemplate.query(
                campaignCodeFindByReferenceQuery,
                ApplicationMapper.CAMPAIGN_CODE,
                type.name(),
                referenceId
            ).stream().findFirst();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<CampaignCode> lockCampaign(Long campaignId) {
        requireTransaction();
        return jdbcTemplate.query(
                campaignCodeLockQuery,
                ApplicationMapper.CAMPAIGN_CODE,
                campaignId
            ).stream().findFirst();
    }

    // USAGE UPDATES AND REDEMPTION OPERATIONS
    @Override
    @Transactional
    public int updateCampaignUsageLimit(CampaignUsageLimit value) {
        return jdbcTemplate.update(
                campaignUsageLimitUpdateQuery,
                value.getPerUserLimit(),
                value.getGlobalLimit(),
                value.getMinimumOrderValue(),
                value.getMaximumDiscount(),
                value.getUpdatedBy(),
                value.getUpdatedAt(),
                value.getCampaignId(),
                value.getVersion()
            );
    }

    @Override
    public long countSuccessfulRedemptions(Long campaignId) {
        return count(campaignRedemptionCountSuccessfulQuery, campaignId);
    }

    @Override
    public long countOccupiedRedemptions(Long campaignId, LocalDateTime now) {
        return count(campaignRedemptionCountOccupiedQuery, campaignId, now);
    }

    @Override
    public long countOccupiedByUserRedemptions(Long campaignId, String userId, LocalDateTime now) {
        return count(campaignRedemptionCountOccupiedByUserQuery, campaignId, userId, now);
    }

    @Override
    public Optional<CampaignRedemption> findRedemptionByBooking(Long campaignId, String bookingId) {
        return jdbcTemplate.query(
                campaignRedemptionFindByBookingQuery,
                ApplicationMapper.CAMPAIGN_REDEMPTION,
                campaignId,
                bookingId
            ).stream().findFirst();
    }

    @Override
    @Transactional
    public int confirmRedemption(Long id, LocalDateTime now) {
        return jdbcTemplate.update(campaignRedemptionConfirmQuery, now, now, id, now);
    }

    @Override
    @Transactional
    public int releaseRedemption(Long id, RedemptionStatus status, LocalDateTime now) {
        if (status != RedemptionStatus.RELEASED && status != RedemptionStatus.FAILED && status != RedemptionStatus.CANCELLED) throw new IllegalArgumentException("Invalid release status");
        return jdbcTemplate.update(campaignRedemptionReleaseQuery, status.name(), now, now, id);
    }

    @Override
    public List<CampaignRedemption> findExpiredReservations(LocalDateTime now, int limit) {
        return jdbcTemplate.query(
                campaignRedemptionExpiredReservationsQuery,
                ApplicationMapper.CAMPAIGN_REDEMPTION,
                now,
                limit
            );
    }

    @Override
    @Transactional
    public int retryRedemption(CampaignRedemption value) {
        return jdbcTemplate.update(
                campaignRedemptionRetryQuery,
                value.getUserId(),
                value.getEventId(),
                value.getVendorId(),
                value.getEligibleOrderAmount(),
                value.getDiscountAmount(),
                value.getPayableAmount(),
                value.getReservedAt(),
                value.getReservationExpiresAt(),
                value.getUpdatedAt(),
                value.getRedemptionId()
            );
    }

    @Override
    @Transactional
    public int updateReferralStatus(ReferralTracking value, ReferralStatus expected) {
        return jdbcTemplate.update(
                referralTrackingUpdateStatusQuery,
                value.getReferralStatus().name(),
                value.getRedemptionId(),
                value.getRewardAmount(),
                value.getQualifiedAt(),
                value.getRewardedAt(),
                value.getUpdatedAt(),
                value.getReferralId(),
                expected.name()
            );
    }

    // DASHBOARD SUMMARY AND ANALYTICS

    @Override
    public Map<String, Object> getDiscountOfferSummary(LocalDateTime now) {
        return jdbcTemplate.queryForMap(discountOfferSummaryQuery, now, now, now, now, "DISCOUNT_OFFER");
    }

    @Override
    public Map<String, Object> getPromoCodeSummary(LocalDateTime now) {
        return jdbcTemplate.queryForMap(promoCodeSummaryQuery, now, now, now, now, "PROMO_CODE");
    }

    @Override
    public Map<String, Object> getAnalyticsSummary(LocalDateTime from, LocalDateTime until, LocalDateTime now) {
        return jdbcTemplate.queryForMap(
                analyticsSummaryQuery,
                from,
                until,
                from,
                until,
                now,
                now,
                now,
                from,
                until
            );
    }

    @Override
    public List<Map<String, Object>> getCampaignPerformance(
            LocalDateTime from,
            LocalDateTime until,
            CampaignType type
        ) {
        return jdbcTemplate.queryForList(
                analyticsPerformanceQuery,
                from,
                until,
                from,
                until,
                enumName(type),
                enumName(type)
            );
    }

    @Override
    public List<CampaignRedemption> getRedemptionReport(
            LocalDateTime from,
            LocalDateTime until,
            CampaignType type,
            int page,
            int size
        ) {
        return jdbcTemplate.query(
                analyticsRedemptionsQuery,
                ApplicationMapper.CAMPAIGN_REDEMPTION,
                pageArgs(new Object[] {from, until, enumName(type), enumName(type)}, page, size)
            );
    }

    @Override
    public Map<String, Object> getMonthlyMetrics(LocalDateTime from, LocalDateTime until, CampaignType type) {
        return jdbcTemplate.queryForMap(analyticsMonthlyQuery, from, until, enumName(type), enumName(type));
    }

    @Override
    public long countCampaignsCreated(CampaignType type, LocalDateTime from, LocalDateTime until) {
        return count(analyticsCreatedCountQuery, type.name(), from, until);
    }

    // VALIDITY MANAGEMENT
    @Override
    public List<Map<String, Object>> findValidityCampaigns(
            CampaignType type,
            CampaignStatus status,
            LocalDateTime from,
            LocalDateTime until,
            int page,
            int size
        ) {
        return jdbcTemplate.queryForList(
                validityListQuery,
                pageArgs(new Object[] {enumName(type), enumName(type), enumName(status), enumName(status), from, from, until, until}, page, size)
            );
    }

    @Override
    public List<Map<String, Object>> getValiditySummary() {
        return jdbcTemplate.queryForList(validitySummaryQuery);
    }

    private static String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }

    private long count(String sql, Object... args) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class, args);
        return count == null ? 0L : count;
    }

    private Long insert(String sql, Object... args) {
        KeyHolder holder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
            return statement;
        }, holder);
        Number key = holder.getKey();
        if (key == null) throw new IllegalStateException("Generated ID not returned");
        return key.longValue();
    }

    private static void requireTransaction() {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
            throw new IllegalStateException("An outer writable service transaction is required for locking");
        }
    }

    private static Object[] filters(String search, String type, String status,
            LocalDateTime from, LocalDateTime until, String eventId) {
        String keyword = search == null || search.isBlank() ? null : "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
        return new Object[] {keyword, keyword, keyword, type, type, status, status, from, from, until, until, eventId, eventId};
    }

    private static Object[] pageArgs(Object[] args, int page, int size) {
        if (page < 0 || size < 1 || size > 1000) throw new IllegalArgumentException("Invalid page or size");
        Object[] result = Arrays.copyOf(args, args.length + 2);
        result[args.length] = size;
        result[args.length + 1] = (long) page * size;
        return result;
    }

    private static String sortColumn(String sort, String id, String name, String code, boolean descending) {
        String column = switch (sort == null ? "id" : sort) {
            case "id" -> id;
            case "name" -> name;
            case "code" -> code;
            case "createdAt" -> "created_at";
            case "validFrom" -> "valid_from";
            case "validUntil" -> "valid_until";
            case "discountValue" -> "discount_value";
            default -> throw new IllegalArgumentException("Invalid sort field");
        };
        return "c." + column + (descending ? " DESC" : " ASC") + ", c." + id + " ASC";
    }
}
