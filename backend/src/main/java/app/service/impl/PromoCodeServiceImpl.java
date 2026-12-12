package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import app.dao.OffersDao;
import app.dao.PromoCodeDao;
import app.dao.BookingDao;

import app.dto.*;
import app.entity.*;
import app.util.*;

import app.service.PromoCodeService;
import app.service.OffersService.BookingGateway;

import app.exception.InvalidBookingException;
import app.exception.ResourceNotFoundException;
import app.exception.GlobalExceptionHandler.*;

@Service
@Validated
@Transactional(isolation = Isolation.READ_COMMITTED)
public class PromoCodeServiceImpl
        extends CampaignServiceSupport
        implements PromoCodeService {

    private final PromoCodeDao promoCodeDao;

    private final BookingDao bookingDao;

    private final Validator requestValidator;

    // CONSTRUCTOR INJECTION

    public PromoCodeServiceImpl(
            OffersDao offersDao,
            Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider,
            PromoCodeDao promoCodeDao,
            BookingDao bookingDao) {

        super(offersDao, validator, gatewayProvider);

        this.promoCodeDao = promoCodeDao;
        this.bookingDao = bookingDao;
        this.requestValidator = validator;
    }

    // ==================================================
    // ADMIN REQUEST VALIDATION
    // ==================================================

    private void validateAdminPromoRequest(
            PromoCodeRequestDTO request) {

        if (request == null) {

            throw new BadRequestException(
                    "Promo code request is required"
            );
        }

        Set<ConstraintViolation<PromoCodeRequestDTO>>
                violations = requestValidator.validate(
                        request,
                        PromoCodeRequestDTO.AdminValidation.class
                );

        if (!violations.isEmpty()) {

            throw new ConstraintViolationException(
                    violations
            );
        }
    }

    // ==================================================
    // CREATE PROMO CODE
    // ==================================================

    @Override
    public PromoCodeResponseDTO createPromoCode(
            PromoCodeRequestDTO request,
            String adminId) {

        validateAdmin(adminId);

        validateAdminPromoRequest(request);

        validateRequest(request);

        LocalDateTime currentTime = currentDateTime();

        String code =
                normalizeCode(request.getPromoCode());

        checkDuplicateCode(code);

        PromoCode promoCode = new PromoCode();

        promoCode.setCampaignName(
                request.getCampaignName()
        );

        promoCode.setCampaignType(
                request.getCampaignType()
        );

        promoCode.setDescription(
                request.getDescription()
        );

        promoCode.setDiscountType(
                request.getDiscountType()
        );

        promoCode.setDiscountValue(
                request.getDiscountValue()
        );

        promoCode.setValidFrom(
                request.getValidFrom()
        );

        promoCode.setValidUntil(
                request.getValidUntil()
        );

        promoCode.setApplicability(
                request.getApplicability()
        );

        promoCode.setEnabled(
                request.getEnabled()
        );

        promoCode.setPromoCode(code);

        promoCode.setCampaignStatus(
                calculateStatus(
                        request.getEnabled(),
                        request.getValidFrom(),
                        request.getValidUntil(),
                        currentTime
                )
        );

        promoCode.setCreatedBy(adminId);

        promoCode.setUpdatedBy(adminId);

        promoCode.setCreatedAt(currentTime);

        promoCode.setUpdatedAt(currentTime);

        Long id =
                offersDao.createPromoCode(promoCode);

        registerCampaign(
                CampaignType.PROMO_CODE,
                id,
                code,
                request.getUsageLimit(),
                request.getPerUserLimit(),
                request.getMinimumOrderValue(),
                request.getMaximumDiscount(),
                request.getApplicableEvents(),
                adminId,
                currentTime
        );

        return toPromoCode(
                requireRecord(
                        offersDao.findPromoCodeById(id)
                )
        );
    }

    // ==================================================
    // UPDATE PROMO CODE
    // ==================================================

    @Override
    public PromoCodeResponseDTO updatePromoCode(
            Long id,
            PromoCodeRequestDTO request,
            String adminId) {

        validateAdmin(adminId);

        validateAdminPromoRequest(request);

        validateRequest(request);

        CampaignCode campaign =
                lockCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        id
                );

        PromoCode promoCode =
                requireRecord(
                        offersDao.lockPromoCode(id)
                );

        if (promoCode.getArchivedAt() != null) {

            throw new InvalidStatusException(
                    "Campaign is archived"
            );
        }

        if (!Objects.equals(
                promoCode.getPromoCode(),
                normalizeCode(request.getPromoCode()))) {

            throw new BadRequestException(
                    "Campaign code is immutable"
            );
        }

        if (!Objects.equals(
                promoCode.getEnabled(),
                request.getEnabled())) {

            throw new BadRequestException(
                    "Use the status endpoint to change enabled status"
            );
        }

        LocalDateTime currentTime =
                currentDateTime();

        CampaignStatus previousStatus =
                promoCode.getCampaignStatus();

        promoCode.setCampaignName(
                request.getCampaignName()
        );

        promoCode.setCampaignType(
                request.getCampaignType()
        );

        promoCode.setDescription(
                request.getDescription()
        );

        promoCode.setDiscountType(
                request.getDiscountType()
        );

        promoCode.setDiscountValue(
                request.getDiscountValue()
        );

        promoCode.setValidFrom(
                request.getValidFrom()
        );

        promoCode.setValidUntil(
                request.getValidUntil()
        );

        promoCode.setApplicability(
                request.getApplicability()
        );

        promoCode.setUpdatedBy(adminId);

        promoCode.setUpdatedAt(currentTime);

        verifyUpdatedRows(
                offersDao.updatePromoCode(promoCode)
        );

        // UPDATE USAGE LIMITS

        saveUsageLimits(
                getUsageLimits(campaign.getCampaignId()),
                request.getUsageLimit(),
                request.getPerUserLimit(),
                request.getMinimumOrderValue(),
                request.getMaximumDiscount(),
                adminId,
                currentTime
        );

        // UPDATE APPLICABLE EVENTS

        replaceApplicableEvents(
                campaign.getCampaignId(),
                request.getApplicableEvents(),
                currentTime
        );

        // CALCULATE UPDATED CAMPAIGN STATUS

        CampaignStatus newStatus =
                calculateAutomaticStatus(
                        previousStatus,
                        promoCode.getEnabled(),
                        promoCode.getValidFrom(),
                        promoCode.getValidUntil(),
                        currentTime
                );

        saveCampaignStatus(
                campaign,
                previousStatus,
                newStatus,
                promoCode.getEnabled(),
                "Campaign updated",
                adminId,
                currentTime
        );

        return toPromoCode(
                requireRecord(
                        offersDao.findPromoCodeById(id)
                )
        );
    }

    // ==================================================
    // GET PROMO CODE BY ID
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PromoCodeResponseDTO getPromoCode(Long id) {

        PromoCode promoCode =
                requireRecord(
                        offersDao.findPromoCodeById(id)
                );

        if (promoCode.getArchivedAt() != null) {

            throw new ResourceNotFoundException(
                    "Campaign not found"
            );
        }

        return toPromoCode(promoCode);
    }

    // ==================================================
    // GET ALL PROMO CODES
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PaginationResponseDTO<PromoCodeResponseDTO>
            getPromoCodes(CampaignFilterDTO filter) {

        validateFilter(filter);

        String type =
                name(filter.getPromoCampaignType());

        String state =
                name(filter.getStatus());

        List<PromoCode> rows =
                offersDao.searchPromoCodes(
                        filter.getSearch(),
                        type,
                        state,
                        filter.getFromDate(),
                        filter.getToDate(),
                        filter.getEventId(),
                        filter.getSortBy(),
                        "DESC".equalsIgnoreCase(
                                filter.getSortDirection()
                        ),
                        filter.getPage(),
                        filter.getSize()
                );

        long total =
                offersDao.countPromoCodes(
                        filter.getSearch(),
                        type,
                        state,
                        filter.getFromDate(),
                        filter.getToDate(),
                        filter.getEventId()
                );

        List<PromoCodeResponseDTO> responses =
                new ArrayList<>();

        for (PromoCode promoCode : rows) {

            responses.add(
                    toPromoCode(promoCode)
            );
        }

        return buildPage(
                Collections.unmodifiableList(responses),
                filter,
                total
        );
    }

    // ==================================================
    // ENTITY TO RESPONSE DTO
    // ==================================================

    private PromoCodeResponseDTO toPromoCode(
            PromoCode promoCode) {

        PromoCodeResponseDTO response =
                new PromoCodeResponseDTO();

        BeanUtils.copyProperties(
                promoCode,
                response
        );

        Long campaignId =
                findCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        promoCode.getPromoCodeId()
                ).getCampaignId();

        CampaignUsageLimit usageLimit =
                getUsageLimits(campaignId);

        long successfulUsage =
                offersDao.countSuccessfulRedemptions(
                        campaignId
                );

        long occupiedUsage =
                offersDao.countOccupiedRedemptions(
                        campaignId,
                        currentDateTime()
                );

        response.setCampaignId(campaignId);

        response.setApplicableEvents(
                getApplicableEvents(campaignId)
        );

        response.setUsageLimit(
                usageLimit.getGlobalLimit()
        );

        response.setPerUserLimit(
                usageLimit.getPerUserLimit()
        );

        response.setMinimumOrderValue(
                usageLimit.getMinimumOrderValue()
        );

        response.setMaximumDiscount(
                usageLimit.getMaximumDiscount()
        );

        response.setTotalRedemptions(
                successfulUsage
        );

        response.setReservedUsage(
                Math.max(
                        0,
                        occupiedUsage - successfulUsage
                )
        );

        response.setRemainingUsage(
                calculateRemainingUsage(
                        usageLimit.getGlobalLimit(),
                        occupiedUsage
                )
        );

        response.setUnlimitedUsage(
                usageLimit.getGlobalLimit() == null
        );

        response.setExpired(
                promoCode.getValidUntil() != null
                && !promoCode.getValidUntil()
                             .isAfter(currentDateTime())
        );

        // REFERRAL TRACKING

        List<ReferralTracking> referrals =
                offersDao.findReferralTrackingsByCampaignId(
                        campaignId
                );

        response.setTotalReferrals(
                (long) referrals.size()
        );

        response.setSuccessfulReferrals(
                referrals.stream()
                        .filter(referral ->
                                referral.getReferralStatus()
                                        == ReferralStatus.QUALIFIED
                                || referral.getReferralStatus()
                                        == ReferralStatus.REWARDED
                        )
                        .count()
        );

        // TOTAL DISCOUNT GIVEN

        BigDecimal totalDiscount =
                offersDao.findCampaignRedemptionsByCampaignId(
                                campaignId
                        )
                        .stream()
                        .filter(redemption ->
                                redemption.getRedemptionStatus()
                                        == RedemptionStatus.SUCCESS
                        )
                        .map(CampaignRedemption::getDiscountAmount)
                        .filter(Objects::nonNull)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        response.setTotalDiscountGiven(
                totalDiscount
        );

        return response;
    }

    // ==================================================
    // UPDATE PROMO CODE STATUS
    // ==================================================

    @Override
    public void updatePromoCodeStatus(
            Long id,
            CampaignStatusRequestDTO request,
            String adminId) {

        validateAdmin(adminId);

        validateRequest(request);

        CampaignCode campaign =
                lockCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        id
                );

        updateManualStatus(
                campaign,
                request,
                adminId
        );
    }

    // ==================================================
    // ARCHIVE PROMO CODE
    // ==================================================

    @Override
    public void archivePromoCode(
            Long id,
            String adminId) {

        validateAdmin(adminId);

        CampaignCode campaign =
                lockCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        id
                );

        Snapshot campaignDetails =
                getCampaignSnapshot(campaign);

        LocalDateTime currentTime =
                currentDateTime();

        long occupiedUsage =
                offersDao.countOccupiedRedemptions(
                        campaign.getCampaignId(),
                        currentTime
                );

        long successfulUsage =
                offersDao.countSuccessfulRedemptions(
                        campaign.getCampaignId()
                );

        if (occupiedUsage > successfulUsage) {

            throw new InvalidStatusException(
                    "Campaign has pending reservations"
            );
        }

        verifyUpdatedRows(
                offersDao.archivePromoCode(
                        id,
                        adminId,
                        currentTime
                )
        );

        saveStatusHistory(
                campaign.getCampaignId(),
                campaignDetails.status(),
                CampaignStatus.ARCHIVED,
                "Archived",
                adminId,
                currentTime
        );
    }

    // ==================================================
    // GET PROMO CODE SUMMARY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PromoCodeSummaryDTO getPromoCodeSummary() {

        Map<String, Object> metrics =
                offersDao.getPromoCodeSummary(
                        currentDateTime()
                );

        PromoCodeSummaryDTO response =
                new PromoCodeSummaryDTO();

        response.setTotalPromoCodes(
                readLong(metrics, "total")
        );

        response.setActiveCodes(
                readLong(metrics, "active")
        );

        response.setInactiveCodes(
                readLong(metrics, "inactive")
        );

        response.setExpiredCodes(
                readLong(metrics, "expired")
        );

        response.setTotalRedemptions(
                readLong(metrics, "total_usage")
        );

        List<PromoCode> rows =
                offersDao.findAllPromoCodes();

        response.setMarketingCampaigns(
                rows.stream()
                        .filter(promoCode ->
                                promoCode.getCampaignType()
                                        == PromoCampaignType.MARKETING
                        )
                        .count()
        );

        response.setReferralCampaigns(
                rows.stream()
                        .filter(promoCode ->
                                promoCode.getCampaignType()
                                        == PromoCampaignType.REFERRAL
                        )
                        .count()
        );

        response.setTotalDiscountGiven(
                rows.stream()
                        .map(this::toPromoCode)
                        .map(
                                PromoCodeResponseDTO
                                        ::getTotalDiscountGiven
                        )
                        .filter(Objects::nonNull)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        )
        );

        return response;
    }

    // ==================================================
    // GET REFERRAL TRACKING
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public List<ReferralTrackingDTO> getReferrals(
            Long promoId) {

        PromoCode promo =
                requireRecord(
                        offersDao.findPromoCodeById(promoId)
                );

        Long campaignId =
                findCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        promoId
                ).getCampaignId();

        return offersDao
                .findReferralTrackingsByCampaignId(
                        campaignId
                )
                .stream()
                .map(referral -> {

                    ReferralTrackingDTO response =
                            new ReferralTrackingDTO();

                    BeanUtils.copyProperties(
                            referral,
                            response
                    );

                    response.setCampaignName(
                            promo.getCampaignName()
                    );

                    response.setPromoCode(
                            promo.getPromoCode()
                    );

                    return response;
                })
                .toList();
    }

    // ==================================================
    // CUSTOMER - VALIDATE PROMO CODE
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public PromoCodeResponseDTO validatePromoCode(
            PromoCodeRequestDTO requestDto) {

        if (requestDto == null
                || requestDto.getPromoCode() == null
                || requestDto.getPromoCode().isBlank()) {

            throw new InvalidBookingException(
                    "Please enter a promo code"
            );
        }

        BigDecimal subtotal =
                requestDto.getTicketSubtotal();

        if (subtotal == null
                || subtotal.signum() <= 0) {

            throw new InvalidBookingException(
                    "Invalid ticket subtotal"
            );
        }

        String code =
                normalizeCode(
                        requestDto.getPromoCode()
                );

        if (!code.matches("^[A-Z0-9_-]{3,50}$")) {

            throw new InvalidBookingException(
                    "Invalid promo code format"
            );
        }

        PromoCodeResponseDTO response =
                new PromoCodeResponseDTO();

        response.setPromoCode(code);

        response.setTicketSubtotal(subtotal);

        PromoCode promo;

        try {

            promo = promoCodeDao.getPromoCodeByCode(
                    code
            );

        } catch (ResourceNotFoundException ex) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Invalid promo code"
            );
        }

        if (promo == null) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Invalid promo code"
            );
        }

        LocalDateTime now = currentDateTime();

        // CHECK ARCHIVED STATUS

        if (promo.getArchivedAt() != null) {

            return invalidResponse(
                    response,
                    subtotal,
                    "This promo code is no longer available"
            );
        }

        // CHECK ENABLED STATUS

        if (!Boolean.TRUE.equals(
                promo.getEnabled())) {

            return invalidResponse(
                    response,
                    subtotal,
                    "This promo code is disabled"
            );
        }

        // CHECK VALIDITY CONFIGURATION

        if (promo.getValidFrom() == null
                || promo.getValidUntil() == null) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Invalid promo code validity configuration"
            );
        }

        // CHECK START DATE

        if (now.isBefore(
                promo.getValidFrom())) {

            return invalidResponse(
                    response,
                    subtotal,
                    "This promo code is not yet valid"
            );
        }

        // CHECK EXPIRY DATE

        if (!now.isBefore(
                promo.getValidUntil())) {

            return invalidResponse(
                    response,
                    subtotal,
                    "This promo code has expired"
            );
        }

        // CHECK CAMPAIGN STATUS

        CampaignStatus effectiveStatus =
                calculateAutomaticStatus(
                        promo.getCampaignStatus(),
                        promo.getEnabled(),
                        promo.getValidFrom(),
                        promo.getValidUntil(),
                        now
                );

        if (effectiveStatus != CampaignStatus.ACTIVE) {

            return invalidResponse(
                    response,
                    subtotal,
                    "This promo code is inactive"
            );
        }

        // GET CAMPAIGN REGISTRY

        CampaignCode campaign =
                findCampaignRegistry(
                        CampaignType.PROMO_CODE,
                        promo.getPromoCodeId()
                );

        Long campaignId =
                campaign.getCampaignId();

        // GET USAGE LIMITS

        CampaignUsageLimit usageLimit =
                getUsageLimits(campaignId);

        long occupiedUsage =
                offersDao.countOccupiedRedemptions(
                        campaignId,
                        now
                );

        // GLOBAL USAGE LIMIT VALIDATION

        if (usageLimit.getGlobalLimit() != null
                && occupiedUsage >= usageLimit.getGlobalLimit()) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Promo code usage limit has been reached"
            );
        }

        // MINIMUM ORDER VALUE VALIDATION

        BigDecimal minimumOrderValue =
                usageLimit.getMinimumOrderValue();

        if (minimumOrderValue != null
                && subtotal.compareTo(minimumOrderValue) < 0) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Minimum purchase amount is ₹"
                            + minimumOrderValue
            );
        }

        // VALIDATE DISCOUNT CONFIGURATION

        if (promo.getDiscountType() == null
                || promo.getDiscountValue() == null
                || promo.getDiscountValue().signum() <= 0) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Invalid discount configuration"
            );
        }

        BigDecimal discount;

        String discountType =
                promo.getDiscountType().name();

        // PERCENTAGE DISCOUNT

        if ("PERCENTAGE".equals(discountType)) {

            if (promo.getDiscountValue()
                    .compareTo(BigDecimal.valueOf(100)) > 0) {

                return invalidResponse(
                        response,
                        subtotal,
                        "Invalid percentage discount"
                );
            }

            discount = subtotal
                    .multiply(
                            promo.getDiscountValue()
                    )
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );

        // FIXED AMOUNT DISCOUNT

        } else if ("FIXED".equals(discountType)
                || "FLAT".equals(discountType)
                || "FLAT_AMOUNT".equals(discountType)) {

            discount =
                    promo.getDiscountValue();

        } else {

            return invalidResponse(
                    response,
                    subtotal,
                    "Unsupported promo discount type"
            );
        }

        // MAXIMUM DISCOUNT VALIDATION

        BigDecimal maximumDiscount =
                usageLimit.getMaximumDiscount();

        if (maximumDiscount != null) {

            discount =
                    discount.min(maximumDiscount);
        }

        if (discount.signum() < 0) {

            return invalidResponse(
                    response,
                    subtotal,
                    "Invalid maximum discount configuration"
            );
        }

        // DISCOUNT MUST NOT EXCEED SUBTOTAL

        discount = discount
                .min(subtotal)
                .setScale(
                        2,
                        RoundingMode.DOWN
                );

        // CALCULATE FINAL AMOUNT

        BigDecimal finalAmount =
                subtotal.subtract(discount);

        // SUCCESS RESPONSE

        response.setValid(true);

        response.setMessage(
                "Promo code validated successfully"
        );

        response.setPromoCodeId(
                promo.getPromoCodeId()
        );

        response.setCampaignId(campaignId);

        response.setDiscountType(
                promo.getDiscountType()
        );

        response.setDiscountValue(
                promo.getDiscountValue()
        );

        response.setDiscountAmount(discount);

        response.setFinalAmount(finalAmount);

        return response;
    }

    // ==================================================
    // INVALID PROMO CODE RESPONSE
    // ==================================================

    private PromoCodeResponseDTO invalidResponse(
            PromoCodeResponseDTO response,
            BigDecimal subtotal,
            String message) {

        response.setValid(false);

        response.setMessage(message);

        response.setDiscountAmount(
                BigDecimal.ZERO.setScale(2)
        );

        response.setFinalAmount(subtotal);

        return response;
    }

    // ==================================================
    // CUSTOMER - APPLY PROMO CODE TO BOOKING
    // ==================================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PromoCodeResponseDTO applyPromoCode(
            String bookingId,
            PromoCodeRequestDTO requestDto) {

        // VALIDATE BOOKING ID

        if (bookingId == null
                || bookingId.isBlank()) {

            throw new InvalidBookingException(
                    "Booking ID is required"
            );
        }

        // VALIDATE PROMO CODE

        if (requestDto == null
                || requestDto.getPromoCode() == null
                || requestDto.getPromoCode().isBlank()) {

            throw new InvalidBookingException(
                    "Promo code is required"
            );
        }

        // GET BOOKING FROM DATABASE

        Booking booking =
                bookingDao.getBookingById(bookingId);

        if (booking == null) {

            throw new ResourceNotFoundException(
                    "Booking not found"
            );
        }

        // CHECK BOOKING STATUS

        if (!"PENDING".equalsIgnoreCase(
                String.valueOf(
                        booking.getBookingStatus()
                ))) {

            throw new InvalidBookingException(
                    "Promo code can only be applied to pending bookings"
            );
        }

        // GET ACTUAL BOOKING AMOUNT

        BigDecimal subtotal =
                booking.getTotalAmount();

        if (subtotal == null
                || subtotal.signum() <= 0) {

            throw new InvalidBookingException(
                    "Invalid booking amount"
            );
        }

        // CREATE VALIDATION REQUEST

        PromoCodeRequestDTO validationRequest =
                new PromoCodeRequestDTO();

        validationRequest.setPromoCode(
                requestDto.getPromoCode()
        );

        validationRequest.setTicketSubtotal(
                subtotal
        );

        // VALIDATE PROMO CODE

        PromoCodeResponseDTO response =
                validatePromoCode(validationRequest);

        if (!response.isValid()) {

            return response;
        }

        // UPDATE BOOKING WITH PROMO CODE

        boolean updated =
                bookingDao.applyPromoCode(
                        bookingId,
                        response.getPromoCode(),
                        response.getDiscountAmount()
                );

        if (!updated) {

            throw new InvalidBookingException(
                    "Unable to apply promo code to booking"
            );
        }

        response.setMessage(
                "Promo code applied successfully"
        );

        return response;
    }
}