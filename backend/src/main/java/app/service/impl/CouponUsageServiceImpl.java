package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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
import app.dto.*;
import app.entity.*;
import app.util.*;
import app.service.OffersService.BookingGateway;
import app.service.OffersService.BookingSnapshot;
import app.exception.GlobalExceptionHandler.*;

import app.service.CouponUsageService;

@Service
@Validated
@Transactional(isolation = Isolation.READ_COMMITTED)
public class CouponUsageServiceImpl extends CampaignServiceSupport implements CouponUsageService {

    public CouponUsageServiceImpl(OffersDao offersDao, Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider) {
        super(offersDao, validator, gatewayProvider);
    }

    @Override
    public CouponUsageDTO getCouponUsage(Long couponId) {
        CampaignCode campaign = lockCampaignRegistry(CampaignType.COUPON, couponId);
        Snapshot campaignDetails = getCampaignSnapshot(campaign);
        CampaignUsageLimit usageLimit = getUsageLimits(campaign.getCampaignId());
        CouponUsageDTO response = new CouponUsageDTO();
        BeanUtils.copyProperties(usageLimit, response);
        long successfulUsage = offersDao.countSuccessfulRedemptions(campaign.getCampaignId());
        long occupiedUsage = offersDao.countOccupiedRedemptions(campaign.getCampaignId(), currentDateTime());
        response.setCouponId(couponId);
        response.setCouponCode(campaign.getCode());
        response.setCampaignName(campaignDetails.name());
        response.setCampaignType(campaign.getCampaignType());
        response.setTotalUsage(successfulUsage);
        response.setReservedUsage(Math.max(0, occupiedUsage - successfulUsage));
        response.setRemainingUsage(calculateRemainingUsage(usageLimit.getGlobalLimit(), occupiedUsage));
        response.setUnlimitedUsage(usageLimit.getGlobalLimit() == null);
        response.setLimitReached(usageLimit.getGlobalLimit() != null && occupiedUsage >= usageLimit.getGlobalLimit());
        response.setUsagePercentage(usageLimit.getGlobalLimit() == null ? null
                : calculatePercentage(BigDecimal.valueOf(successfulUsage), BigDecimal.valueOf(usageLimit.getGlobalLimit())));
        response.setCampaignStatus(campaignDetails.status());
        return response;
    }

    @Override
    public CouponUsageDTO updateCouponUsageLimits(Long couponId, CouponUsageLimitRequestDTO request, String adminId) {
        validateAdmin(adminId);
        validateRequest(request);
        CampaignCode campaign = lockCampaignRegistry(CampaignType.COUPON, couponId);
        if (getCampaignSnapshot(campaign).status() == CampaignStatus.ARCHIVED) {
            throw new InvalidStatusException("Campaign is archived");
        }
        CampaignUsageLimit usageLimit = getUsageLimits(campaign.getCampaignId());
        if (!Objects.equals(usageLimit.getVersion(), request.getVersion())) {
            throw new InvalidStatusException("Usage settings changed; refresh and retry");
        }
        saveUsageLimits(usageLimit, request.getGlobalLimit(), request.getPerUserLimit(), request.getMinimumOrderValue(),
                request.getMaximumDiscount(), adminId, currentDateTime());
        return getCouponUsage(couponId);
    }

    @Override
    public List<RedemptionResponseDTO> getCouponRedemptions(Long couponId) {
        Long id = findCampaignRegistry(CampaignType.COUPON, couponId).getCampaignId();
        return offersDao.findCampaignRedemptionsByCampaignId(id).stream().map(this::toRedemptionResponse).toList();
    }

    private BookingSnapshot getOwnedBooking(String id, String user) {
        if (user == null || user.isBlank()) {
            throw new UnauthorizedException("Authentication required");
        }
        BookingSnapshot bookingDetails = getBookingGateway().lockBooking(id);
        if (bookingDetails == null) {
            throw new ResourceNotFoundException("Booking not found");
        }
        if (!Objects.equals(user, bookingDetails.userId())) {
            throw new ForbiddenException("Booking does not belong to this user");
        }
        return bookingDetails;
    }

    private CouponValidationResponseDTO validateEligibility(CampaignCode campaign, BookingSnapshot bookingDetails, LocalDateTime currentTime) {
        Snapshot campaignDetails = getCampaignSnapshot(campaign);
        CampaignUsageLimit usageLimit = getUsageLimits(campaign.getCampaignId());
        if (!bookingDetails.eligibleForDiscount()) {
            throw new InvalidCouponException("Booking is not eligible for discounts");
        }
        if (!campaignDetails.until().isAfter(currentTime)) {
            throw new CouponExpiredException("Campaign has expired");
        }
        if (campaignDetails.from().isAfter(currentTime)) {
            throw new CouponNotStartedException("Campaign has not started");
        }
        if (!campaignDetails.enabled() || !Set.of(CampaignStatus.ACTIVE, CampaignStatus.SCHEDULED).contains(campaignDetails.status())) {
            throw new CouponInactiveException("Campaign is not active");
        }
        if (campaignDetails.applicability() == ApplicabilityType.SPECIFIC_EVENTS && !getApplicableEvents(campaign.getCampaignId()).contains(bookingDetails.eventId())) {
            throw new CouponNotApplicableException("Event not eligible");
        }
        if (campaignDetails.applicability() == ApplicabilityType.SPECIFIC_VENDORS
                && offersDao.findCampaignVendorsByCampaignId(campaign.getCampaignId()).stream()
                        .noneMatch(value -> Objects.equals(value.getVendorId(), bookingDetails.vendorId()))) {
            throw new CouponNotApplicableException("Vendor not eligible");
        }
        if (campaignDetails.referral()) {
            getBookingGateway().requireReferralEligibility(campaign.getCampaignId(), bookingDetails.userId());
        }
        Optional<CampaignRedemption> existing = offersDao.findRedemptionByBooking(campaign.getCampaignId(), bookingDetails.bookingId());
        if (existing.isPresent() && (existing.get().getRedemptionStatus() == RedemptionStatus.SUCCESS
                || existing.get().getRedemptionStatus() == RedemptionStatus.RESERVED)) {
            throw new RedemptionException("Booking already has a redemption or reservation");
        }
        long occupiedUsage = offersDao.countOccupiedRedemptions(campaign.getCampaignId(), currentTime),
                userOccupied = offersDao.countOccupiedByUserRedemptions(campaign.getCampaignId(), bookingDetails.userId(), currentTime);
        if (usageLimit.getGlobalLimit() != null && occupiedUsage >= usageLimit.getGlobalLimit()) {
            throw new UsageLimitExceededException("Global limit reached");
        }
        if (usageLimit.getPerUserLimit() != null && userOccupied >= usageLimit.getPerUserLimit()) {
            throw new UsageLimitExceededException("Per-user limit reached");
        }
        BigDecimal amount = bookingDetails.eligibleAmount();
        if (amount == null || amount.signum() < 0) {
            throw new InvalidDiscountException("Invalid booking amount");
        }
        if (amount.compareTo(usageLimit.getMinimumOrderValue()) < 0) {
            throw new MinimumOrderValueException("Minimum order value not met");
        }
        BigDecimal value = campaignDetails.value();
        if (value == null || value.signum() <= 0
                || (campaignDetails.discountType() == DiscountType.PERCENTAGE && value.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new InvalidDiscountException("Invalid discount configuration");
        }
        BigDecimal discount;

        if (campaignDetails.discountType() == DiscountType.PERCENTAGE) {
            discount = amount.multiply(value).movePointLeft(2);
        } else {
            discount = value;
        }
        if (usageLimit.getMaximumDiscount() != null) {
            discount = discount.min(usageLimit.getMaximumDiscount());
        }
        discount = discount.min(amount).setScale(2, RoundingMode.DOWN);
        CouponValidationResponseDTO response = new CouponValidationResponseDTO();
        response.setValid(true);
        response.setMessage("Campaign is eligible");
        response.setCampaignId(campaign.getCampaignId());
        response.setCampaignType(campaign.getCampaignType());
        response.setCouponCode(campaign.getCode());
        if (campaign.getCampaignType() == CampaignType.COUPON) {
            response.setCouponId(campaign.getReferenceId());
        }
        response.setCampaignName(campaignDetails.name());
        response.setDiscountType(campaignDetails.discountType());
        response.setDiscountValue(value);
        response.setEligibleOrderAmount(amount);
        response.setDiscountAmount(discount);
        response.setPayableAmount(amount.subtract(discount));
        response.setMinimumOrderValue(usageLimit.getMinimumOrderValue());
        response.setMaximumDiscount(usageLimit.getMaximumDiscount());
        response.setRemainingUsage(calculateRemainingUsage(usageLimit.getGlobalLimit(), occupiedUsage));
        response.setRemainingUserUsage(calculateRemainingUsage(usageLimit.getPerUserLimit(), userOccupied));
        response.setCampaignStatus(CampaignStatus.ACTIVE);
        response.setValidUntil(campaignDetails.until());
        return response;
    }

    private CampaignCode lockCampaignByCode(String code) {
        return requireRecord(offersDao.lockCampaign(requireRecord(offersDao.findCampaignByCode(normalizeCode(code))).getCampaignId()));
    }

    // Check eligibility without creating a redemption reservation.
    @Override
    public CouponValidationResponseDTO validateCoupon(CouponValidationRequestDTO request, String userId) {
        validateRequest(request);
        CampaignCode campaign = lockCampaignByCode(request.getCouponCode());
        return validateEligibility(campaign, getOwnedBooking(request.getBookingId(), userId), currentDateTime());
    }

    // Lock campaign and booking, validate eligibility, then reserve usage and discount.
    @Override
    public RedemptionResponseDTO applyCoupon(CouponApplyRequestDTO request, String userId) {
        validateRequest(request);
        CampaignCode campaign = lockCampaignByCode(request.getCouponCode());
        BookingSnapshot bookingDetails = getOwnedBooking(request.getBookingId(), userId);
        LocalDateTime currentTime = currentDateTime();
        Optional<CampaignRedemption> previous = offersDao.findRedemptionByBooking(campaign.getCampaignId(), bookingDetails.bookingId());
        if (previous.isPresent() && previous.get().getRedemptionStatus() == RedemptionStatus.RESERVED
                && !previous.get().getReservationExpiresAt().isAfter(currentTime)) {
            verifyUpdatedRows(offersDao.releaseRedemption(previous.get().getRedemptionId(), RedemptionStatus.RELEASED, currentTime));
            getBookingGateway().releaseDiscount(bookingDetails.bookingId(), previous.get().getRedemptionId());
        }
        bookingDetails = getOwnedBooking(request.getBookingId(), userId);
        CouponValidationResponseDTO validation = validateEligibility(campaign, bookingDetails, currentTime);
        CampaignRedemption redemption = new CampaignRedemption();
        redemption.setCampaignId(campaign.getCampaignId());
        redemption.setUserId(bookingDetails.userId());
        redemption.setBookingId(bookingDetails.bookingId());
        redemption.setEventId(bookingDetails.eventId());
        redemption.setVendorId(bookingDetails.vendorId());
        redemption.setEligibleOrderAmount(validation.getEligibleOrderAmount());
        redemption.setDiscountAmount(validation.getDiscountAmount());
        redemption.setPayableAmount(validation.getPayableAmount());
        redemption.setRedemptionStatus(RedemptionStatus.RESERVED);
        redemption.setReservedAt(currentTime);
        redemption.setUpdatedAt(currentTime);
        redemption.setReservationExpiresAt(
                currentTime.plusMinutes(15).isBefore(validation.getValidUntil()) ? currentTime.plusMinutes(15) : validation.getValidUntil());
        Long id;
        if (previous.isPresent()) {
            id = previous.get().getRedemptionId();
            redemption.setRedemptionId(id);
            verifyUpdatedRows(offersDao.retryRedemption(redemption));
        } else {
            id = offersDao.createCampaignRedemption(redemption);
        }
        getBookingGateway().reserveDiscount(bookingDetails.bookingId(), id, redemption.getDiscountAmount());
        return toRedemptionResponse(requireRecord(offersDao.findCampaignRedemptionById(id)));
    }

    @Override
    public RedemptionResponseDTO releaseCoupon(CouponReleaseRequestDTO request, String userId) {
        validateRequest(request);
        CampaignRedemption initial = requireRecord(offersDao.findCampaignRedemptionById(request.getRedemptionId()));
        requireRecord(offersDao.lockCampaign(initial.getCampaignId()));
        getOwnedBooking(request.getBookingId(), userId);
        CampaignRedemption redemption = requireRecord(offersDao.findCampaignRedemptionById(request.getRedemptionId()));
        if (!Objects.equals(redemption.getUserId(), userId) || !Objects.equals(redemption.getBookingId(), request.getBookingId())) {
            throw new ForbiddenException("Redemption does not belong to booking");
        }
        if (redemption.getRedemptionStatus() == RedemptionStatus.RELEASED) {
            return toRedemptionResponse(redemption);
        }
        verifyUpdatedRows(offersDao.releaseRedemption(redemption.getRedemptionId(), RedemptionStatus.RELEASED, currentDateTime()));
        getBookingGateway().releaseDiscount(redemption.getBookingId(), redemption.getRedemptionId());
        return toRedemptionResponse(requireRecord(offersDao.findCampaignRedemptionById(redemption.getRedemptionId())));
    }

    // Only confirm redemption after the existing payment service verifies success.
    @Override
    public RedemptionResponseDTO confirmPayment(Long id) {
        CampaignRedemption initial = requireRecord(offersDao.findCampaignRedemptionById(id));
        CampaignCode campaign = requireRecord(offersDao.lockCampaign(initial.getCampaignId()));
        CampaignRedemption redemption = requireRecord(offersDao.findCampaignRedemptionById(id));
        getBookingGateway().lockBooking(redemption.getBookingId());
        getBookingGateway().verifySuccessfulPayment(redemption.getBookingId(), id, redemption.getPayableAmount());
        if (redemption.getRedemptionStatus() == RedemptionStatus.SUCCESS) {
            return toRedemptionResponse(redemption);
        }
        verifyUpdatedRows(offersDao.confirmRedemption(id, currentDateTime()));
        if (getCampaignSnapshot(campaign).referral()) {
            getBookingGateway().recordSuccessfulReferral(campaign.getCampaignId(), redemption.getUserId(), id);
        }
        return toRedemptionResponse(requireRecord(offersDao.findCampaignRedemptionById(id)));
    }

    // Release expired reservations and restore booking discount state.
    @Override
    public int releaseExpiredReservations() {
        LocalDateTime currentTime = currentDateTime();
        int count = 0;
        List<CampaignRedemption> rows = offersDao.findExpiredReservations(currentTime, 100).stream().sorted(Comparator
                .comparing(CampaignRedemption::getCampaignId).thenComparing(CampaignRedemption::getRedemptionId))
                .toList();
        for (CampaignRedemption initial : rows) {
            requireRecord(offersDao.lockCampaign(initial.getCampaignId()));
            getBookingGateway().lockBooking(initial.getBookingId());
            CampaignRedemption redemption = requireRecord(offersDao.findCampaignRedemptionById(initial.getRedemptionId()));
            if (redemption.getRedemptionStatus() == RedemptionStatus.RESERVED && !redemption.getReservationExpiresAt().isAfter(currentTime)) {
                verifyUpdatedRows(offersDao.releaseRedemption(redemption.getRedemptionId(), RedemptionStatus.RELEASED, currentTime));
                getBookingGateway().releaseDiscount(redemption.getBookingId(), redemption.getRedemptionId());
                count++;
            }
        }
        return count;
    }
}
