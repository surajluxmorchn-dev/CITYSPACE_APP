package app.service.impl;

import java.sql.Timestamp;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Validator;

import app.dao.OffersDao;

import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusHistoryDTO;
import app.dto.ValidityRequestDTO;
import app.dto.ValidityResponseDTO;
import app.dto.ValiditySummaryDTO;

import app.entity.CampaignCode;
import app.entity.Coupon;
import app.entity.DiscountOffer;
import app.entity.PromoCode;

import app.util.CampaignStatus;
import app.util.CampaignType;
import app.util.DiscountType;

import app.service.OfferValidityService;
import app.service.OffersService.BookingGateway;

import app.exception.GlobalExceptionHandler.InvalidStatusException;

@Service
@Validated
@Transactional(
        isolation = Isolation.READ_COMMITTED,
        readOnly = true
)
public class OfferValidityServiceImpl
        extends CampaignServiceSupport
        implements OfferValidityService {

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public OfferValidityServiceImpl(
            OffersDao offersDao,
            Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider) {

        super(
                offersDao,
                validator,
                gatewayProvider
        );
    }

    // ==========================================
    // GET VALIDITY CAMPAIGNS
    // ==========================================

    @Override
    public List<ValidityResponseDTO> getValidityCampaigns(
            CampaignFilterDTO filter) {

        if (filter == null) {
            filter = new CampaignFilterDTO();
        }

        validateFilter(filter);

        LocalDateTime currentTime = currentDateTime();

        return offersDao.findValidityCampaigns(
                        filter.getCampaignType(),
                        filter.getStatus(),
                        filter.getFromDate(),
                        filter.getToDate(),
                        filter.getPage(),
                        filter.getSize()
                )
                .stream()
                .map(result -> mapValidityResponse(
                        result,
                        currentTime
                ))
                .toList();
    }

    // ==========================================
    // MAP VALIDITY RESPONSE
    // ==========================================

    private ValidityResponseDTO mapValidityResponse(
            Map<String, Object> result,
            LocalDateTime currentTime) {

        ValidityResponseDTO response =
                new ValidityResponseDTO();

        response.setCampaignId(
                readLong(result, "campaign_id")
        );

        response.setCampaignName(
                readString(result.get("campaign_name"))
        );

        response.setCampaignType(
                readEnum(
                        result.get("campaign_type"),
                        CampaignType.class
                )
        );

        response.setDiscountType(
                readEnum(
                        result.get("discount_type"),
                        DiscountType.class
                )
        );

        response.setCampaignStatus(
                readEnum(
                        result.get("status"),
                        CampaignStatus.class
                )
        );

        // VALIDITY DATES

        LocalDateTime validFrom =
                readDateTime(result.get("valid_from"));

        LocalDateTime validUntil =
                readDateTime(result.get("valid_until"));

        response.setValidFrom(validFrom);

        response.setValidUntil(validUntil);

        response.setCreatedAt(
                readDateTime(result.get("created_at"))
        );

        // ENABLED STATUS

        response.setEnabled(
                readBoolean(result.get("enabled"))
        );

        // EXPIRY STATUS

        response.setExpired(
                validUntil != null
                && !validUntil.isAfter(currentTime)
        );

        // SCHEDULED STATUS

        response.setScheduled(
                validFrom != null
                && validFrom.isAfter(currentTime)
                && Boolean.TRUE.equals(response.getEnabled())
                && response.getCampaignStatus()
                        == CampaignStatus.SCHEDULED
        );

        // REMAINING VALIDITY DAYS

        response.setRemainingDays(
                validUntil != null
                        ? Math.max(
                                0L,
                                ChronoUnit.DAYS.between(
                                        currentTime,
                                        validUntil
                                )
                        )
                        : null
        );

        return response;
    }

    // ==========================================
    // GET VALIDITY SUMMARY
    // ==========================================

    @Override
    public ValiditySummaryDTO getValiditySummary() {

        Map<String, Long> counts = new HashMap<>();

        for (Map<String, Object> result
                : offersDao.getValiditySummary()) {

            String status =
                    readString(result.get("status"));

            if (status == null) {
                continue;
            }

            Long total = readLong(result, "total");

            counts.merge(
                    status.toUpperCase(Locale.ROOT),
                    total != null ? total : 0L,
                    Long::sum
            );
        }

        ValiditySummaryDTO response =
                new ValiditySummaryDTO();

        response.setTotalCampaigns(
                counts.values()
                        .stream()
                        .mapToLong(Long::longValue)
                        .sum()
        );

        response.setActiveCampaigns(
                counts.getOrDefault("ACTIVE", 0L)
        );

        response.setInactiveCampaigns(
                counts.getOrDefault("INACTIVE", 0L)
        );

        response.setScheduledCampaigns(
                counts.getOrDefault("SCHEDULED", 0L)
        );

        response.setExpiredCampaigns(
                counts.getOrDefault("EXPIRED", 0L)
        );

        response.setPausedCampaigns(
                counts.getOrDefault("PAUSED", 0L)
        );

        response.setCompletedCampaigns(
                counts.getOrDefault("COMPLETED", 0L)
        );

        response.setExhaustedCampaigns(
                counts.getOrDefault("EXHAUSTED", 0L)
        );

        return response;
    }

    // ==========================================
    // UPDATE CAMPAIGN VALIDITY
    // ==========================================

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED
    )
    public void updateValidity(
            CampaignType type,
            Long referenceId,
            ValidityRequestDTO request,
            String adminId) {

        validateAdmin(adminId);

        validateRequest(request);

        if (type == null) {

            throw new IllegalArgumentException(
                    "Campaign type is required"
            );
        }

        if (referenceId == null || referenceId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid campaign reference ID"
            );
        }

        LocalDateTime currentTime =
                currentDateTime();

        validateValidityPeriod(
                request.getValidFrom(),
                request.getValidUntil(),
                currentTime
        );

        // LOCK CAMPAIGN REGISTRY

        CampaignCode campaign =
                lockCampaignRegistry(
                        type,
                        referenceId
                );

        // GET EXISTING CAMPAIGN DETAILS

        Snapshot campaignDetails =
                getCampaignSnapshot(campaign);

        // VALIDATE CAMPAIGN STATUS

        if (Set.of(
                CampaignStatus.ARCHIVED,
                CampaignStatus.COMPLETED
        ).contains(campaignDetails.status())) {

            throw new InvalidStatusException(
                    "Campaign is closed"
            );
        }

        // UPDATE VALIDITY BASED ON CAMPAIGN TYPE

        int rows = switch (type) {

            case COUPON ->
                    offersDao.updateCouponValidity(
                            referenceId,
                            request.getValidFrom(),
                            request.getValidUntil(),
                            adminId,
                            currentTime
                    );

            case DISCOUNT_OFFER ->
                    offersDao.updateDiscountOfferValidity(
                            referenceId,
                            request.getValidFrom(),
                            request.getValidUntil(),
                            adminId,
                            currentTime
                    );

            case PROMO_CODE ->
                    offersDao.updatePromoCodeValidity(
                            referenceId,
                            request.getValidFrom(),
                            request.getValidUntil(),
                            adminId,
                            currentTime
                    );
        };

        verifyUpdatedRows(rows);

        // CALCULATE UPDATED CAMPAIGN STATUS

        CampaignStatus nextStatus =
                calculateAutomaticStatus(
                        campaignDetails.status(),
                        campaignDetails.enabled(),
                        request.getValidFrom(),
                        request.getValidUntil(),
                        currentTime
                );

        // UPDATE STATUS AND AUDIT HISTORY

        saveCampaignStatus(
                campaign,
                campaignDetails.status(),
                nextStatus,
                campaignDetails.enabled(),
                "Validity updated",
                adminId,
                currentTime
        );
    }

    // ==========================================
    // AUTOMATIC VALIDITY REFRESH
    // ==========================================

    @Override
    @Transactional(
            isolation = Isolation.READ_COMMITTED
    )
    public int refreshValidity() {

        List<CampaignCode> campaigns =
                new ArrayList<>();

        // ======================================
        // COUPON CAMPAIGNS
        // ======================================

        for (Coupon entity : offersDao.findAllCoupons()) {

            Long campaignId = entity.getCampaignId();

            if (campaignId == null) {
                continue;
            }

            offersDao.findCampaignCodeById(
                    campaignId
            ).ifPresent(campaigns::add);
        }

        // ======================================
        // DISCOUNT OFFER CAMPAIGNS
        // ======================================

        for (DiscountOffer entity
                : offersDao.findAllDiscountOffers()) {

            offersDao.findCampaignByReference(
                    CampaignType.DISCOUNT_OFFER,
                    entity.getOfferId()
            ).ifPresent(campaigns::add);
        }

        // ======================================
        // PROMO CODE CAMPAIGNS
        // ======================================

        for (PromoCode entity
                : offersDao.findAllPromoCodes()) {

            offersDao.findCampaignByReference(
                    CampaignType.PROMO_CODE,
                    entity.getPromoCodeId()
            ).ifPresent(campaigns::add);
        }

        // SORT AND REMOVE DUPLICATE REGISTRY IDS

        List<Long> campaignIds = campaigns.stream()
                .map(CampaignCode::getCampaignId)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        int updatedCount = 0;

        LocalDateTime currentTime =
                currentDateTime();

        for (Long campaignId : campaignIds) {

            // LOCK CAMPAIGN

            CampaignCode campaign =
                    requireRecord(
                            offersDao.lockCampaign(campaignId)
                    );

            // GET CAMPAIGN DETAILS

            Snapshot campaignDetails =
                    getCampaignSnapshot(campaign);

            // CALCULATE AUTOMATIC STATUS

            CampaignStatus nextStatus =
                    calculateAutomaticStatus(
                            campaignDetails.status(),
                            campaignDetails.enabled(),
                            campaignDetails.from(),
                            campaignDetails.until(),
                            currentTime
                    );

            // UPDATE ONLY WHEN STATUS CHANGES

            if (nextStatus != campaignDetails.status()) {

                saveCampaignStatus(
                        campaign,
                        campaignDetails.status(),
                        nextStatus,
                        campaignDetails.enabled(),
                        "Automatic validity update",
                        "SYSTEM",
                        currentTime
                );

                updatedCount++;
            }
        }

        return updatedCount;
    }

    // ==========================================
    // GET CAMPAIGN STATUS HISTORY
    // ==========================================

    @Override
    public List<CampaignStatusHistoryDTO> getStatusHistory(
            Long campaignId) {

        if (campaignId == null || campaignId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid campaign ID"
            );
        }

        requireRecord(
                offersDao.findCampaignCodeById(campaignId)
        );

        return offersDao
                .findCampaignStatusHistorysByCampaignId(
                        campaignId
                )
                .stream()
                .map(statusHistory -> {

                    CampaignStatusHistoryDTO response =
                            new CampaignStatusHistoryDTO();

                    BeanUtils.copyProperties(
                            statusHistory,
                            response
                    );

                    return response;
                })
                .toList();
    }

    // ==========================================
    // VALIDATE VALIDITY PERIOD
    // ==========================================

    private void validateValidityPeriod(
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            LocalDateTime currentTime) {

        if (validFrom == null || validUntil == null) {

            throw new IllegalArgumentException(
                    "Validity start and expiry dates are required"
            );
        }

        if (!validUntil.isAfter(validFrom)) {

            throw new IllegalArgumentException(
                    "Expiry date must be after start date"
            );
        }

        if (!validUntil.isAfter(currentTime)) {

            throw new IllegalArgumentException(
                    "Expiry date must be in the future"
            );
        }
    }

    // ==========================================
    // CONVERT DATABASE DATETIME
    // ==========================================

    private LocalDateTime readDateTime(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof LocalDateTime dateValue) {

            return dateValue;
        }

        if (value instanceof Timestamp timestamp) {

            return timestamp.toLocalDateTime();
        }

        return LocalDateTime.parse(
                value.toString()
                        .trim()
                        .replace(' ', 'T')
        );
    }

    // ==========================================
    // CONVERT STRING
    // ==========================================

    private String readString(Object value) {

        return value != null
                ? value.toString()
                : null;
    }

    // ==========================================
    // CONVERT BOOLEAN
    // ==========================================

    private boolean readBoolean(Object value) {

        if (value instanceof Boolean booleanValue) {

            return booleanValue;
        }

        if (value instanceof Number numberValue) {

            return numberValue.intValue() != 0;
        }

        if (value == null) {

            return false;
        }

        String text = value.toString().trim();

        return "true".equalsIgnoreCase(text)
                || "1".equals(text);
    }

    // ==========================================
    // CONVERT ENUM
    // ==========================================

    private <T extends Enum<T>> T readEnum(
            Object value,
            Class<T> enumType) {

        if (value == null) {

            return null;
        }

        return Enum.valueOf(
                enumType,
                value.toString()
                        .trim()
                        .toUpperCase(Locale.ROOT)
        );
    }
}