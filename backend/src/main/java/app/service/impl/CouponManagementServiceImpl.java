package app.service.impl;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.CouponDao;

import app.dto.CouponAdminResponse;
import app.dto.CouponCheckResponse;
import app.dto.CouponRequest;
import app.dto.CouponSummaryResponse;

import app.entity.Coupon;

import app.exception.InvalidCouponRequestException;

import app.service.CouponManagementService;

import app.util.CampaignStatus;
import app.util.CouponType;

@Service
public class CouponManagementServiceImpl
        implements CouponManagementService {

    private final CouponDao couponDao;

    public CouponManagementServiceImpl(CouponDao couponDao) {

        this.couponDao = couponDao;
    }

    @Value("${coupon.code.prefix}")
    private String couponCodePrefix;

    @Value("${coupon.code.characters}")
    private String couponCodeCharacters;

    @Value("${coupon.code.minLength}")
    private int minLength;

    @Value("${coupon.code.maxLength}")
    private int maxLength;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    // ==================================================
    // CREATE COUPON
    // ==================================================

    @Override
    @Transactional
    public String createCoupon(CouponRequest request) {

        validateCouponRequest(request);

        String couponCode = normalizeCode(
                request.getCouponCode()
        );

        // CHECK DUPLICATE COUPON CODE

        if (couponDao.countCouponCode(couponCode) > 0) {

            throw new InvalidCouponRequestException(
                    "Coupon code already exists"
            );
        }

        LocalDateTime now = currentDateTime();

        Coupon coupon = new Coupon();

        coupon.setCouponId(
                UUID.randomUUID().toString()
        );

        coupon.setCouponCode(couponCode);

        coupon.setCouponName(
                request.getCouponName()
        );

        coupon.setCouponType(
                validateCouponType(
                        request.getCouponType()
                )
        );

        coupon.setCompanyName(
                request.getCompanyName()
        );

        coupon.setDescription(
                request.getDescription()
        );

        coupon.setDiscountType(
                request.getDiscountType()
        );

        coupon.setDiscountValue(
                request.getDiscountValue()
        );

        coupon.setValidFrom(
                request.getValidFrom()
        );

        coupon.setValidUntil(
                request.getValidUntil()
        );

        coupon.setUsageLimit(
                request.getUsageLimit()
        );

        coupon.setTotalUsage(0);

        coupon.setApplicability(
                request.getApplicability()
        );

        // CALCULATE COUPON STATUS

        CampaignStatus requestedStatus =
                request.getCouponStatus() == null
                        ? CampaignStatus.ACTIVE
                        : validateCouponStatus(
                                request.getCouponStatus()
                        );

        if (requestedStatus != CampaignStatus.ACTIVE
                && requestedStatus != CampaignStatus.INACTIVE
                && requestedStatus != CampaignStatus.SCHEDULED) {

            throw new InvalidCouponRequestException(
                    "Invalid initial coupon status"
            );
        }

        boolean enabled =
                requestedStatus != CampaignStatus.INACTIVE;

        CampaignStatus status = calculateCouponStatus(
                enabled,
                request.getValidFrom(),
                request.getValidUntil(),
                request.getUsageLimit(),
                0,
                now
        );

        coupon.setStatus(status);

        coupon.setEnabled(enabled);

        // AUDIT DETAILS

        coupon.setCreatedBy(
                request.getCreatedBy()
        );

        coupon.setUpdatedBy(
                request.getCreatedBy()
        );

        coupon.setCreatedAt(now);

        coupon.setUpdatedAt(now);

        int rowsAffected =
                couponDao.createCoupon(coupon);

        if (rowsAffected != 1) {

            throw new InvalidCouponRequestException(
                    "Unable to create coupon"
            );
        }

        return coupon.getCouponCode();
    }

    // ==================================================
    // GET ALL COUPONS WITH FILTERS
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public List<CouponAdminResponse> getAllCoupons(
            String search,
            String couponCode,
            String couponName,
            String couponType,
            String couponStatus,
            String discountType,
            LocalDate fromDate,
            LocalDate toDate) {

        // VALIDATE DATE FILTER

        if (fromDate != null
                && toDate != null
                && fromDate.isAfter(toDate)) {

            throw new InvalidCouponRequestException(
                    "From date cannot be after to date"
            );
        }

        // VALIDATE COUPON TYPE FILTER

        if (couponType != null
                && !couponType.isBlank()) {

            couponType =
                    validateCouponType(couponType).name();
        }

        // VALIDATE COUPON STATUS FILTER

        if (couponStatus != null
                && !couponStatus.isBlank()) {

            couponStatus =
                    validateCouponStatus(couponStatus).name();
        }

        List<Coupon> coupons =
                couponDao.getAllCoupons(
                        search,
                        couponCode,
                        couponName,
                        couponType,
                        couponStatus,
                        discountType,
                        fromDate,
                        toDate
                );

        return coupons.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ==================================================
    // GET COUPON BY ID
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public CouponAdminResponse getCouponsById(
            String couponId) {

        validateCouponId(couponId);

        Coupon coupon =
                couponDao.getCouponById(couponId);

        if (coupon == null) {

            throw new InvalidCouponRequestException(
                    "Coupon details not found"
            );
        }

        return convertToResponse(coupon);
    }

    // ==================================================
    // UPDATE COUPON
    // ==================================================

    @Override
    @Transactional
    public CouponAdminResponse updateCoupon(
            String couponId,
            CouponRequest request) {

        validateCouponId(couponId);

        validateCouponRequest(request);

        Coupon existingCoupon =
                couponDao.getCouponById(couponId);

        if (existingCoupon == null) {

            throw new InvalidCouponRequestException(
                    "Coupon not found"
            );
        }

        validateEditableCoupon(existingCoupon);

        String couponCode = normalizeCode(
                request.getCouponCode()
        );

        // CHECK DUPLICATE CODE ONLY WHEN CHANGED

        if (!couponCode.equalsIgnoreCase(
                existingCoupon.getCouponCode())) {

            if (couponDao.countCouponCode(couponCode) > 0) {

                throw new InvalidCouponRequestException(
                        "Coupon code already exists"
                );
            }
        }

        // CHECK EXISTING USAGE

        int totalUsage =
                existingCoupon.getTotalUsage() == null
                        ? 0
                        : existingCoupon.getTotalUsage();

        if (request.getUsageLimit() != null
                && request.getUsageLimit() < totalUsage) {

            throw new InvalidCouponRequestException(
                    "Usage limit cannot be below existing usage"
            );
        }

        // PREVENT CODE CHANGES AFTER REDEMPTION

        if (totalUsage > 0
                && !couponCode.equalsIgnoreCase(
                        existingCoupon.getCouponCode())) {

            throw new InvalidCouponRequestException(
                    "Coupon code cannot be changed after usage"
            );
        }

        // UPDATE COUPON DETAILS

        existingCoupon.setCouponCode(couponCode);

        existingCoupon.setCouponName(
                request.getCouponName()
        );

        existingCoupon.setCouponType(
                validateCouponType(
                        request.getCouponType()
                )
        );

        existingCoupon.setCompanyName(
                request.getCompanyName()
        );

        existingCoupon.setDescription(
                request.getDescription()
        );

        existingCoupon.setDiscountType(
                request.getDiscountType()
        );

        existingCoupon.setDiscountValue(
                request.getDiscountValue()
        );

        existingCoupon.setValidFrom(
                request.getValidFrom()
        );

        existingCoupon.setValidUntil(
                request.getValidUntil()
        );

        existingCoupon.setUsageLimit(
                request.getUsageLimit()
        );

        existingCoupon.setApplicability(
                request.getApplicability()
        );

        // STATUS CHANGES MUST USE STATUS ENDPOINT

        if (request.getCouponStatus() != null) {

            CampaignStatus requestedStatus =
                    validateCouponStatus(
                            request.getCouponStatus()
                    );

            if (requestedStatus
                    != existingCoupon.getStatus()) {

                throw new InvalidCouponRequestException(
                        "Use the status endpoint to change coupon status"
                );
            }
        }

        LocalDateTime now = currentDateTime();

        CampaignStatus previousStatus =
                existingCoupon.getStatus();

        // PRESERVE MANUALLY PAUSED OR DISABLED STATUS

        if (previousStatus != CampaignStatus.PAUSED
                && previousStatus != CampaignStatus.INACTIVE) {

            CampaignStatus calculatedStatus =
                    calculateCouponStatus(
                            Boolean.TRUE.equals(
                                    existingCoupon.getEnabled()
                            ),
                            existingCoupon.getValidFrom(),
                            existingCoupon.getValidUntil(),
                            existingCoupon.getUsageLimit(),
                            totalUsage,
                            now
                    );

            existingCoupon.setStatus(
                    calculatedStatus
            );
        }

        existingCoupon.setUpdatedBy(
                request.getCreatedBy()
        );

        existingCoupon.setUpdatedAt(now);

        // UPDATE DATABASE

        boolean updated =
                couponDao.updateCoupon(
                        couponId,
                        existingCoupon
                );

        if (!updated) {

            throw new InvalidCouponRequestException(
                    "Failed to update coupon"
            );
        }

        Coupon updatedCoupon =
                couponDao.getCouponById(couponId);

        if (updatedCoupon == null) {

            throw new InvalidCouponRequestException(
                    "Updated coupon details not found"
            );
        }

        return convertToResponse(updatedCoupon);
    }

    // ==================================================
    // UPDATE COUPON STATUS
    // ==================================================

    @Override
    @Transactional
    public String updateCouponStatus(
            String couponId,
            String status) {

        validateCouponId(couponId);

        CampaignStatus requestedStatus =
                validateCouponStatus(status);

        Coupon coupon =
                couponDao.getCouponById(couponId);

        if (coupon == null) {

            throw new InvalidCouponRequestException(
                    "Coupon not found"
            );
        }

        validateEditableCoupon(coupon);

        LocalDateTime now = currentDateTime();

        int totalUsage =
                coupon.getTotalUsage() == null
                        ? 0
                        : coupon.getTotalUsage();

        // VALIDATE ACTIVATION

        if (requestedStatus == CampaignStatus.ACTIVE) {

            CampaignStatus effectiveStatus =
                    calculateCouponStatus(
                            true,
                            coupon.getValidFrom(),
                            coupon.getValidUntil(),
                            coupon.getUsageLimit(),
                            totalUsage,
                            now
                    );

            if (effectiveStatus != CampaignStatus.ACTIVE) {

                throw new InvalidCouponRequestException(
                        "Coupon cannot be activated. Current eligibility: "
                                + effectiveStatus.name()
                );
            }
        }

        // VALIDATE SCHEDULED STATUS

        if (requestedStatus == CampaignStatus.SCHEDULED
                && !now.isBefore(coupon.getValidFrom())) {

            throw new InvalidCouponRequestException(
                    "Scheduled coupon must have a future start date"
            );
        }

        // VALIDATE EXPIRED STATUS

        if (requestedStatus == CampaignStatus.EXPIRED
                && now.isBefore(coupon.getValidUntil())) {

            throw new InvalidCouponRequestException(
                    "Coupon validity period has not ended"
            );
        }

        // VALIDATE EXHAUSTED STATUS

        if (requestedStatus == CampaignStatus.EXHAUSTED
                && (coupon.getUsageLimit() == null
                || totalUsage < coupon.getUsageLimit())) {

            throw new InvalidCouponRequestException(
                    "Coupon usage limit has not been reached"
            );
        }

        // ARCHIVE MUST USE DELETE ENDPOINT

        if (requestedStatus == CampaignStatus.ARCHIVED) {

            throw new InvalidCouponRequestException(
                    "Use the delete endpoint to archive the coupon"
            );
        }

        coupon.setStatus(requestedStatus);

        coupon.setEnabled(
                requestedStatus == CampaignStatus.ACTIVE
                || requestedStatus == CampaignStatus.SCHEDULED
        );

        coupon.setUpdatedAt(now);

        // SAVE STATUS AND ENABLED FLAG TOGETHER

        boolean updated =
                couponDao.updateCoupon(
                        couponId,
                        coupon
                );

        if (!updated) {

            throw new InvalidCouponRequestException(
                    "Unable to update coupon status"
            );
        }

        return switch (requestedStatus) {

            case ACTIVE ->
                    "Coupon activated successfully";

            case INACTIVE ->
                    "Coupon deactivated successfully";

            case SCHEDULED ->
                    "Coupon scheduled successfully";

            case EXPIRED ->
                    "Coupon marked as expired successfully";

            case PAUSED ->
                    "Coupon paused successfully";

            case COMPLETED ->
                    "Coupon completed successfully";

            case EXHAUSTED ->
                    "Coupon usage limit exhausted";

            case ARCHIVED ->
                    "Coupon archived successfully";
        };
    }

    // ==================================================
    // DELETE / ARCHIVE COUPON
    // ==================================================

    @Override
    @Transactional
    public boolean deleteCoupon(
            String couponId,
            String adminId) {

        validateCouponId(couponId);

        if (adminId == null || adminId.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Admin ID is required"
            );
        }

        Coupon coupon =
                couponDao.getCouponById(couponId);

        if (coupon == null) {

            throw new InvalidCouponRequestException(
                    "Coupon not found"
            );
        }

        if (coupon.getArchivedAt() != null
                || coupon.getStatus()
                        == CampaignStatus.ARCHIVED) {

            throw new InvalidCouponRequestException(
                    "Coupon is already archived"
            );
        }

        boolean deleted =
                couponDao.deleteCoupon(
                        couponId,
                        adminId,
                        currentDateTime()
                );

        if (!deleted) {

            throw new InvalidCouponRequestException(
                    "Unable to archive coupon"
            );
        }

        return true;
    }

    // ==================================================
    // GET COUPON SUMMARY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public CouponSummaryResponse getCouponSummary() {

        return couponDao.getCouponSummary();
    }

    // ==================================================
    // CHECK COUPON CODE AVAILABILITY
    // ==================================================

    @Override
    @Transactional(readOnly = true)
    public CouponCheckResponse checkCouponCode(
            String couponCode) {

        couponCode = normalizeCode(couponCode);

        validateCouponCode(couponCode);

        int count =
                couponDao.countCouponCode(couponCode);

        if (count > 1) {

            throw new InvalidCouponRequestException(
                    "Duplicate coupon code records found"
            );
        }

        if (count == 1) {

            List<String> statuses =
                    couponDao.getCouponStatusesByCode(
                            couponCode
                    );

            boolean active =
                    statuses.stream()
                            .anyMatch(status ->
                                    CampaignStatus.ACTIVE
                                            .name()
                                            .equalsIgnoreCase(status)
                            );

            if (active) {

                throw new InvalidCouponRequestException(
                        "Coupon code already exists and is active"
                );
            }

            throw new InvalidCouponRequestException(
                    "Coupon code already exists"
            );
        }

        CouponCheckResponse response =
                new CouponCheckResponse();

        response.setCouponCode(couponCode);

        response.setAvailable(true);

        response.setMessage(
                "Coupon code is available"
        );

        return response;
    }

    // ==================================================
    // GENERATE COUPON CODE
    // ==================================================

    @Override
    public String generateCouponCode(int length) {

        if (length <= 0
                || length < minLength
                || length > maxLength) {

            throw new InvalidCouponRequestException(
                    "Coupon code length must be between "
                            + minLength
                            + " and "
                            + maxLength
            );
        }

        if (couponCodeCharacters == null
                || couponCodeCharacters.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon code characters are not configured"
            );
        }

        String prefix =
                couponCodePrefix == null
                        ? ""
                        : couponCodePrefix
                                .trim()
                                .toUpperCase(Locale.ROOT);

        String characters =
                couponCodeCharacters
                        .trim()
                        .toUpperCase(Locale.ROOT);

        if (!prefix.matches("^[A-Z0-9]*$")
                || !characters.matches("^[A-Z0-9]+$")) {

            throw new InvalidCouponRequestException(
                    "Invalid coupon code configuration"
            );
        }

        long totalLength =
                (long) prefix.length() + length;

        if (totalLength < 4 || totalLength > 20) {

            throw new InvalidCouponRequestException(
                    "Total coupon code length must be between 4 and 20"
            );
        }

        // GENERATE UNIQUE COUPON CODE

        for (int attempt = 0; attempt < 20; attempt++) {

            StringBuilder code =
                    new StringBuilder(prefix);

            for (int i = 0; i < length; i++) {

                int index =
                        RANDOM.nextInt(
                                characters.length()
                        );

                code.append(
                        characters.charAt(index)
                );
            }

            String couponCode =
                    code.toString();

            if (couponDao.countCouponCode(couponCode) == 0) {

                return couponCode;
            }
        }

        throw new InvalidCouponRequestException(
                "Unable to generate a unique coupon code. "
                        + "Please try again"
        );
    }

    // ==================================================
    // AUTOMATIC COUPON STATUS CALCULATION
    // ==================================================

    private CampaignStatus calculateCouponStatus(
            boolean enabled,
            LocalDateTime validFrom,
            LocalDateTime validUntil,
            Integer usageLimit,
            Integer totalUsage,
            LocalDateTime now) {

        if (validFrom == null || validUntil == null) {

            throw new InvalidCouponRequestException(
                    "Coupon validity dates are required"
            );
        }

        // DISABLED COUPON

        if (!enabled) {

            return CampaignStatus.INACTIVE;
        }

        // EXPIRED COUPON

        if (!now.isBefore(validUntil)) {

            return CampaignStatus.EXPIRED;
        }

        // FUTURE COUPON

        if (now.isBefore(validFrom)) {

            return CampaignStatus.SCHEDULED;
        }

        // USAGE LIMIT REACHED

        int used = totalUsage == null
                ? 0
                : totalUsage;

        if (usageLimit != null
                && used >= usageLimit) {

            return CampaignStatus.EXHAUSTED;
        }

        return CampaignStatus.ACTIVE;
    }

    // ==================================================
    // VALIDATE COUPON ID
    // ==================================================

    private void validateCouponId(String couponId) {

        if (couponId == null
                || couponId.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon ID is required"
            );
        }
    }

    // ==================================================
    // VALIDATE COUPON STATUS
    // ==================================================

    private CampaignStatus validateCouponStatus(
            String status) {

        if (status == null || status.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon status is required"
            );
        }

        try {

            return CampaignStatus.valueOf(
                    status.trim()
                            .toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException ex) {

            throw new InvalidCouponRequestException(
                    "Invalid coupon status: " + status
            );
        }
    }

    // ==================================================
    // VALIDATE COUPON TYPE
    // ==================================================

    private CouponType validateCouponType(
            String couponType) {

        if (couponType == null
                || couponType.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon type is required"
            );
        }

        try {

            return CouponType.valueOf(
                    couponType.trim()
                              .toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException ex) {

            throw new InvalidCouponRequestException(
                    "Coupon type must be CUSTOM or AUTO_GENERATED"
            );
        }
    }

    // ==================================================
    // VALIDATE COUPON CODE
    // ==================================================

    private void validateCouponCode(
            String couponCode) {

        if (!couponCode.matches("^[A-Z0-9]{4,20}$")) {

            throw new InvalidCouponRequestException(
                    "Coupon code must contain 4 to 20 letters or numbers"
            );
        }
    }

    // ==================================================
    // VALIDATE EDITABLE COUPON
    // ==================================================

    private void validateEditableCoupon(
            Coupon coupon) {

        if (coupon.getArchivedAt() != null
                || coupon.getStatus()
                        == CampaignStatus.ARCHIVED) {

            throw new InvalidCouponRequestException(
                    "Archived coupon cannot be modified"
            );
        }

        if (coupon.getStatus()
                == CampaignStatus.COMPLETED) {

            throw new InvalidCouponRequestException(
                    "Completed coupon cannot be modified"
            );
        }
    }

    // ==================================================
    // VALIDATE COUPON REQUEST
    // ==================================================

    private void validateCouponRequest(
            CouponRequest request) {

        if (request == null) {

            throw new InvalidCouponRequestException(
                    "Coupon request cannot be null"
            );
        }

        validateCouponCode(
                normalizeCode(request.getCouponCode())
        );

        validateCouponType(
                request.getCouponType()
        );

        if (request.getCouponName() == null
                || request.getCouponName().isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon name is required"
            );
        }

        // VALIDITY VALIDATION

        if (request.getValidFrom() == null
                || request.getValidUntil() == null) {

            throw new InvalidCouponRequestException(
                    "Coupon validity dates are required"
            );
        }

        if (!request.getValidUntil()
                .isAfter(request.getValidFrom())) {

            throw new InvalidCouponRequestException(
                    "Expiry date must be after start date"
            );
        }

        if (!request.getValidUntil()
                .isAfter(currentDateTime())) {

            throw new InvalidCouponRequestException(
                    "Expiry date must be in the future"
            );
        }

        // DISCOUNT TYPE VALIDATION

        if (request.getDiscountType() == null
                || request.getDiscountType().isBlank()) {

            throw new InvalidCouponRequestException(
                    "Discount type is required"
            );
        }

        // DISCOUNT VALUE VALIDATION

        if (request.getDiscountValue() == null
                || request.getDiscountValue().signum() <= 0) {

            throw new InvalidCouponRequestException(
                    "Discount value must be greater than zero"
            );
        }

        if ("PERCENTAGE".equalsIgnoreCase(
                request.getDiscountType())
                && request.getDiscountValue()
                        .compareTo(
                                BigDecimal.valueOf(100)
                        ) > 0) {

            throw new InvalidCouponRequestException(
                    "Percentage discount cannot exceed 100"
            );
        }

        // USAGE LIMIT VALIDATION

        if (request.getUsageLimit() != null
                && request.getUsageLimit() <= 0) {

            throw new InvalidCouponRequestException(
                    "Usage limit must be greater than zero"
            );
        }

        // STATUS VALIDATION

        if (request.getCouponStatus() != null) {

            validateCouponStatus(
                    request.getCouponStatus()
            );
        }

        // ADMIN ID VALIDATION

        if (request.getCreatedBy() == null
                || request.getCreatedBy().isBlank()) {

            throw new InvalidCouponRequestException(
                    "Admin ID is required"
            );
        }
    }

    // ==================================================
    // NORMALIZE COUPON CODE
    // ==================================================

    private String normalizeCode(String couponCode) {

        if (couponCode == null
                || couponCode.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Coupon code is required"
            );
        }

        return couponCode.trim()
                         .toUpperCase(Locale.ROOT);
    }

    // ==================================================
    // CURRENT DATE AND TIME
    // ==================================================

    private LocalDateTime currentDateTime() {

        return LocalDateTime.now(ZONE);
    }

    // ==================================================
    // ENTITY TO RESPONSE DTO CONVERSION
    // ==================================================

    private CouponAdminResponse convertToResponse(
            Coupon coupon) {

        CouponAdminResponse response =
                new CouponAdminResponse();

        response.setCouponId(
                coupon.getCouponId()
        );

        response.setCampaignId(
                coupon.getCampaignId()
        );

        response.setCouponCode(
                coupon.getCouponCode()
        );

        response.setCouponName(
                coupon.getCouponName()
        );

        // ENUM TO STRING CONVERSION

        response.setCouponType(
                coupon.getCouponType() == null
                        ? null
                        : coupon.getCouponType().name()
        );

        response.setCompanyName(
                coupon.getCompanyName()
        );

        response.setDescription(
                coupon.getDescription()
        );

        response.setCategoryId(
                coupon.getCategoryId()
        );

        response.setVendorId(
                coupon.getVendorId()
        );

        response.setImage(
                coupon.getImage()
        );

        response.setDiscountDisplay(
                coupon.getDiscountDisplay()
        );

        response.setDiscountType(
                coupon.getDiscountType()
        );

        response.setDiscountValue(
                coupon.getDiscountValue()
        );

        response.setMinimumBookingAmount(
                coupon.getMinimumBookingAmount()
        );

        response.setMaximumDiscount(
                coupon.getMaximumDiscount()
        );

        response.setValidFrom(
                coupon.getValidFrom()
        );

        response.setValidUntil(
                coupon.getValidUntil()
        );

        response.setUsageLimit(
                coupon.getUsageLimit()
        );

        int totalUsage =
                coupon.getTotalUsage() == null
                        ? 0
                        : coupon.getTotalUsage();

        response.setTotalUsage(totalUsage);

        // CALCULATE REMAINING USAGE

        Integer remainingUsage =
                coupon.getUsageLimit() == null
                        ? null
                        : Math.max(
                                0,
                                coupon.getUsageLimit()
                                        - totalUsage
                        );

        response.setRemainingUsage(
                remainingUsage
        );

        // ENUM TO STRING STATUS

        response.setCouponStatus(
                coupon.getCouponStatus()
        );

        response.setApplicability(
                coupon.getApplicability()
        );

        response.setEnabled(
                coupon.getEnabled()
        );

        // AUDIT DETAILS

        response.setCreatedBy(
                coupon.getCreatedBy()
        );

        response.setUpdatedBy(
                coupon.getUpdatedBy()
        );

        response.setCreatedAt(
                coupon.getCreatedAt()
        );

        response.setUpdatedAt(
                coupon.getUpdatedAt()
        );

        return response;
    }
}