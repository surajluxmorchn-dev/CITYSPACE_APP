package app.service.impl;

import java.math.*;
import java.time.*;
import java.util.*;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;

import app.dao.*;
import app.dto.*;
import app.entity.*;
import app.exception.GlobalExceptionHandler.*;
import app.service.OffersService.BookingGateway;
import app.util.*;
import jakarta.validation.*;

public abstract class CampaignServiceSupport {

    protected final OffersDao offersDao;
    private final Validator validator;
    private final ObjectProvider<BookingGateway> gatewayProvider;
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    protected CampaignServiceSupport(OffersDao offersDao, Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider) {
        this.offersDao = offersDao;
        this.validator = validator;
        this.gatewayProvider = gatewayProvider;
    }

    // The existing CitySpace booking/security adapter must be configured.
    protected BookingGateway getBookingGateway() {

        BookingGateway gateway =
                gatewayProvider.getIfAvailable();

        if (gateway == null) {

            throw new IllegalStateException(
                    "CitySpace booking/security gateway "
                    + "is not configured");
        }

        return gateway;
    }

    protected void validateAdmin(String adminId) {

        getBookingGateway().requireAdmin(adminId);
    }

    protected LocalDateTime currentDateTime() {
        return LocalDateTime.now(ZONE);
    }

    protected <T> T requireRecord(Optional<T> value) {
        return value.orElseThrow(() -> new ResourceNotFoundException("Record not found"));
    }

    protected void validateRequest(Object request) {
        if (request == null) {
            throw new BadRequestException("Request is required");
        }
        Set<ConstraintViolation<Object>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    protected void verifyUpdatedRows(int rows) {
        if (rows != 1) {
            throw new InvalidStatusException("Record changed or no longer available");
        }
    }

    protected String name(Enum<?> value) {
        return value == null ? null : value.name();
    }

    protected String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    protected void checkDuplicateCode(String code) {
        if (offersDao.findCampaignByCode(code).isPresent() || offersDao.findCouponByCode(code).isPresent()
                || offersDao.findDiscountOfferByCode(code).isPresent() || offersDao.findPromoCodeByCode(code).isPresent()) {
            throw new DuplicateResourceException("Campaign code already exists: " + code);
        }
    }

    protected CampaignCode findCampaignRegistry(CampaignType type, Long id) {
        return requireRecord(offersDao.findCampaignByReference(type, id));
    }

    protected CampaignCode lockCampaignRegistry(CampaignType type, Long id) {
        return requireRecord(offersDao.lockCampaign(findCampaignRegistry(type, id).getCampaignId()));
    }

    protected CampaignUsageLimit getUsageLimits(Long id) {
        return offersDao.findCampaignUsageLimitsByCampaignId(id).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Campaign usage configuration missing"));
    }

    protected List<String> getApplicableEvents(Long id) {
        List<CampaignEvent> campaignEvents = offersDao.findCampaignEventsByCampaignId(id);
        List<String> eventIds = new ArrayList<>();

        for (CampaignEvent campaignEvent : campaignEvents) {
            eventIds.add(campaignEvent.getEventId());
        }

        return Collections.unmodifiableList(eventIds);
    }

    protected void replaceApplicableEvents(Long id, List<String> events, LocalDateTime currentTime) {
        offersDao.deleteCampaignEventsByCampaignId(id);
        if (events == null) {
            return;
        }
        for (String event : new LinkedHashSet<>(events)) {
            getBookingGateway().requireEvent(event);
            CampaignEvent campaignEvent = new CampaignEvent();
            campaignEvent.setCampaignId(id);
            campaignEvent.setEventId(event);
            campaignEvent.setCreatedAt(currentTime);
            offersDao.createCampaignEvent(campaignEvent);
        }
    }

    protected CampaignStatus calculateStatus(boolean enabled, LocalDateTime from, LocalDateTime until, LocalDateTime currentTime) {
        if (!enabled) {
            return CampaignStatus.INACTIVE;
        }
        if (!until.isAfter(currentTime)) {
            return CampaignStatus.EXPIRED;
        }
        if (from.isAfter(currentTime)) {
            return CampaignStatus.SCHEDULED;
        }

        return CampaignStatus.ACTIVE;
    }

    protected void saveStatusHistory(Long id, CampaignStatus previousStatus, CampaignStatus newStatus, String reason, String changedBy,
            LocalDateTime currentTime) {
        if (previousStatus == newStatus) {
            return;
        }
        CampaignStatusHistory statusHistory = new CampaignStatusHistory();
        statusHistory.setCampaignId(id);
        statusHistory.setPreviousStatus(previousStatus);
        statusHistory.setNewStatus(newStatus);
        statusHistory.setReason(reason);
        statusHistory.setChangedBy(changedBy);
        statusHistory.setChangedAt(currentTime);
        offersDao.createCampaignStatusHistory(statusHistory);
    }

    // Create the common registry entry, usage configuration and event associations.
    protected Long registerCampaign(CampaignType type, Long reference, String code, Integer global, Integer perUser,
            BigDecimal minimum, BigDecimal maximum, List<String> events, String admin, LocalDateTime currentTime) {
        CampaignCode campaignCode = new CampaignCode();
        campaignCode.setCampaignType(type);
        campaignCode.setReferenceId(reference);
        campaignCode.setCode(code);
        campaignCode.setCreatedAt(currentTime);
        Long id = offersDao.createCampaignCode(campaignCode);
        CampaignUsageLimit usageLimit = new CampaignUsageLimit();
        usageLimit.setCampaignId(id);
        usageLimit.setGlobalLimit(global);
        usageLimit.setPerUserLimit(perUser);
        usageLimit.setMinimumOrderValue(minimum);
        usageLimit.setMaximumDiscount(maximum);
        usageLimit.setVersion(0L);
        usageLimit.setCreatedBy(admin);
        usageLimit.setUpdatedBy(admin);
        usageLimit.setCreatedAt(currentTime);
        usageLimit.setUpdatedAt(currentTime);
        offersDao.createCampaignUsageLimit(usageLimit);
        replaceApplicableEvents(id, events, currentTime);
        return id;
    }

    protected void saveUsageLimits(CampaignUsageLimit limit, Integer global, Integer perUser, BigDecimal minimum,
            BigDecimal maximum, String changedBy, LocalDateTime currentTime) {
        if (global != null && offersDao.countOccupiedRedemptions(limit.getCampaignId(), currentTime) > global) {
            throw new UsageLimitExceededException("New global limit is below occupied usage");
        }
        limit.setGlobalLimit(global);
        limit.setPerUserLimit(perUser);
        limit.setMinimumOrderValue(minimum);
        limit.setMaximumDiscount(maximum);
        limit.setUpdatedBy(changedBy);
        limit.setUpdatedAt(currentTime);
        verifyUpdatedRows(offersDao.updateCampaignUsageLimit(limit));
    }

    protected long readLong(Map<String, Object> result, String key) {
        Object value = result.get(key);
        return value == null ? 0L : ((Number) value).longValue();
    }

    protected BigDecimal readMoney(Map<String, Object> result, String key) {
        Object value = result.get(key);
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }

    protected BigDecimal calculatePercentage(BigDecimal numerator, BigDecimal denominator) {
        return denominator.signum() == 0 ? null : numerator.multiply(BigDecimal.valueOf(100)).divide(denominator, 2, RoundingMode.HALF_UP);
    }

    protected BigDecimal calculateGrowth(BigDecimal current, BigDecimal previous) {
        return calculatePercentage(current.subtract(previous), previous);
    }

    protected Long calculateRemainingUsage(Integer limit, long occupiedUsage) {
        if (limit == null) {
            return null; // Unlimited usage.
        }

        return Math.max(0L, limit.longValue() - occupiedUsage);
    }

    protected <T> PaginationResponseDTO<T> buildPage(List<T> results, CampaignFilterDTO filter, long totalElements) {
        int totalPages = (int) Math.min(Integer.MAX_VALUE, (totalElements + filter.getSize() - 1) / filter.getSize());
        boolean last = filter.getPage() >= totalPages - 1;
        return new PaginationResponseDTO<>(results, filter.getPage(), filter.getSize(), totalElements, totalPages, filter.getPage() == 0, last, !last,
                filter.getPage() > 0);
    }

    protected void validateFilter(CampaignFilterDTO filter) {
        validateRequest(filter);
        if (Set.of("updatedAt", "status").contains(filter.getSortBy())) {
            throw new BadRequestException("Sorting field is not supported by existing DAO");
        }
        if ((long) filter.getPage() * filter.getSize() > Integer.MAX_VALUE) {
            throw new BadRequestException("Page offset too large");
        }
    }

    protected record Snapshot(String name, DiscountType discountType, BigDecimal value, LocalDateTime from,
            LocalDateTime until, CampaignStatus status, boolean enabled, ApplicabilityType applicability,
            boolean referral) {
    }

    // Read and lock the underlying coupon, offer or promo code using its campaign type.
    protected Snapshot getCampaignSnapshot(CampaignCode campaign) {
        return switch (campaign.getCampaignType()) {
        case COUPON -> {
            Coupon campaignEntity = requireRecord(offersDao.lockCoupon(campaign.getReferenceId()));
            yield new Snapshot(campaignEntity.getCouponName(), DiscountType.valueOf(campaignEntity.getDiscountType()), campaignEntity.getDiscountValue(),
                    campaignEntity.getValidFrom(), campaignEntity.getValidUntil(), CampaignStatus.valueOf(campaignEntity.getCouponStatus()),
                    Boolean.TRUE.equals(campaignEntity.getEnabled()), ApplicabilityType.valueOf(campaignEntity.getApplicability()), false);
        }
        case DISCOUNT_OFFER -> {
            DiscountOffer campaignEntity = requireRecord(offersDao.lockDiscountOffer(campaign.getReferenceId()));
            yield new Snapshot(campaignEntity.getOfferName(), campaignEntity.getDiscountType(), campaignEntity.getDiscountValue(), campaignEntity.getValidFrom(),
                    campaignEntity.getValidUntil(), campaignEntity.getOfferStatus(), Boolean.TRUE.equals(campaignEntity.getEnabled()), campaignEntity.getApplicability(),
                    false);
        }
        case PROMO_CODE -> {
            PromoCode campaignEntity = requireRecord(offersDao.lockPromoCode(campaign.getReferenceId()));
            yield new Snapshot(campaignEntity.getCampaignName(), campaignEntity.getDiscountType(), campaignEntity.getDiscountValue(), campaignEntity.getValidFrom(),
                    campaignEntity.getValidUntil(), campaignEntity.getCampaignStatus(), Boolean.TRUE.equals(campaignEntity.getEnabled()), campaignEntity.getApplicability(),
                    campaignEntity.getCampaignType() == PromoCampaignType.REFERRAL);
        }
        };
    }

    protected CampaignStatus calculateAutomaticStatus(CampaignStatus previousStatus, boolean enabled, LocalDateTime from, LocalDateTime until,
            LocalDateTime currentTime) {
        if (Set.of(CampaignStatus.ARCHIVED, CampaignStatus.COMPLETED, CampaignStatus.PAUSED, CampaignStatus.INACTIVE)
                .contains(previousStatus)) {
            return previousStatus;
        }
        return calculateStatus(enabled, from, until, currentTime);
    }

    protected void saveCampaignStatus(CampaignCode campaign, CampaignStatus previousStatus, CampaignStatus newStatus, boolean enabled, String reason,
            String changedBy, LocalDateTime currentTime) {
        if (previousStatus == newStatus) {
            return;
        }
        int rows = switch (campaign.getCampaignType()) {
        case COUPON -> offersDao.updateCouponStatus(campaign.getReferenceId(), newStatus, enabled, changedBy, currentTime);
        case DISCOUNT_OFFER -> offersDao.updateDiscountOfferStatus(campaign.getReferenceId(), newStatus, enabled, changedBy, currentTime);
        case PROMO_CODE -> offersDao.updatePromoCodeStatus(campaign.getReferenceId(), newStatus, enabled, changedBy, currentTime);
        };
        verifyUpdatedRows(rows);
        saveStatusHistory(campaign.getCampaignId(), previousStatus, newStatus, reason, changedBy, currentTime);
    }

    protected void updateManualStatus(CampaignCode campaign, CampaignStatusRequestDTO request, String changedBy) {
        Snapshot campaignDetails = getCampaignSnapshot(campaign);
        LocalDateTime currentTime = currentDateTime();
        CampaignStatus target = request.getStatus();
        if (Set.of(CampaignStatus.ARCHIVED, CampaignStatus.COMPLETED).contains(campaignDetails.status())) {
            throw new InvalidStatusException("Campaign is closed");
        }
        if (target == CampaignStatus.ACTIVE && calculateStatus(true, campaignDetails.from(), campaignDetails.until(), currentTime) != CampaignStatus.ACTIVE) {
            throw new InvalidValidityException("Campaign is outside its validity period");
        }
        if (target == CampaignStatus.ACTIVE) {
            CampaignUsageLimit usageLimit = getUsageLimits(campaign.getCampaignId());
            long occupiedUsage = offersDao.countOccupiedRedemptions(
                    campaign.getCampaignId(), currentTime);
            Long remainingUsage = calculateRemainingUsage(
                    usageLimit.getGlobalLimit(), occupiedUsage);

            if (remainingUsage != null && remainingUsage == 0L) {
                throw new UsageLimitExceededException("Global usage limit reached");
            }
        }
        saveCampaignStatus(campaign, campaignDetails.status(), target, target == CampaignStatus.ACTIVE, request.getReason(), changedBy, currentTime);
    }

    protected RedemptionResponseDTO toRedemptionResponse(CampaignRedemption redemption) {
        RedemptionResponseDTO response = new RedemptionResponseDTO();
        BeanUtils.copyProperties(redemption, response);
        CampaignCode campaign = requireRecord(offersDao.findCampaignCodeById(redemption.getCampaignId()));
        response.setCampaignType(campaign.getCampaignType());
        response.setCouponCode(campaign.getCode());
        response.setCampaignName(switch (campaign.getCampaignType()) {
        case COUPON -> requireRecord(offersDao.findCouponById(campaign.getReferenceId())).getCouponName();
        case DISCOUNT_OFFER -> requireRecord(offersDao.findDiscountOfferById(campaign.getReferenceId())).getOfferName();
        case PROMO_CODE -> requireRecord(offersDao.findPromoCodeById(campaign.getReferenceId())).getCampaignName();
        });
        return response;
    }
}
