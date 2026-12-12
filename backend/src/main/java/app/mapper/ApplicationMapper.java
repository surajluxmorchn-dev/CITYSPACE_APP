package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.DocumentRecordProjection;
import app.dto.DocumentVendorInfoDto;
import app.dto.HomepageSectionRequest;
import app.dto.HomepageSectionResponse;
import app.dto.VendorDocumentDto;
import app.dto.VendorListingDto;
import app.dto.VendorListingVisibilityDto;
import app.dto.VendorRecordProjection;
import app.dto.VendorRegistrationDto;
import app.entity.Coupon;
import app.entity.DiscountOffer;
import app.entity.PromoCode;
import app.entity.CampaignCode;
import app.entity.CampaignUsageLimit;
import app.entity.CampaignEvent;
import app.entity.CampaignVendor;
import app.entity.CampaignRedemption;
import app.entity.CampaignStatusHistory;
import app.entity.ReferralTracking;
import app.entity.CampaignInteraction;
import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.HomepageSection;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;
import app.entity.VendorActionHistory;
import app.entity.VendorBlockSettings;
import app.entity.VendorBooking;
import app.entity.VendorEarnings;
import app.entity.VendorReview;
import app.util.DiscountType;
import app.util.ApplicabilityType;
import app.util.CampaignStatus;
import app.util.PromoCampaignType;
import app.util.CampaignType;
import app.util.RedemptionStatus;
import app.util.ReferralStatus;
import app.util.InteractionType;
import app.util.BlockReason;
import app.util.DocumentCategory;
import app.util.DocumentStatus;
import app.util.PayoutStatus;
import app.util.VendorActionType;
import app.util.VendorCategory;
import app.util.VendorStatus;

@Component
public class ApplicationMapper {

    public static final RowMapper<DiningRegistration> DINING =
            ApplicationMapper::mapDining;

    public static final RowMapper<EventsRegistrationEntity> EVENTS =
            ApplicationMapper::mapEvents;

    public static final RowMapper<VendorActionHistory> HISTORY =
            ApplicationMapper::mapHistory;

    public static final RowMapper<VendorBlockSettings> SETTINGS =
            ApplicationMapper::mapSettings;

    public static final RowMapper<VendorBooking> BOOKING =
            ApplicationMapper::mapBooking;

    public static final RowMapper<VendorEarnings> EARNINGS =
            ApplicationMapper::mapEarnings;

    public static final RowMapper<VendorReview> REVIEW =
            ApplicationMapper::mapReview;

    public static final RowMapper<VendorRecordProjection> VENDOR_RECORD =
            ApplicationMapper::mapVendorRecord;

    public static final RowMapper<DocumentRecordProjection> DOCUMENT_RECORD =
            ApplicationMapper::mapDocumentRecord;

    public static final RowMapper<VendorListingDto> VENDOR_LISTING =
            ApplicationMapper::mapVendorListing;

    public static final RowMapper<VendorListingVisibilityDto> VENDOR_LISTING_VISIBILITY =
            ApplicationMapper::mapVendorListingVisibility;

    // Offers and coupons row mappers

    public static final RowMapper<Coupon> COUPON = (rs, rowNum) -> {

        Coupon value = new Coupon();

        // PRIMARY KEY

        value.setCouponId(
                rs.getString("coupon_id"));

        value.setCampaignId(
                rs.getObject("campaign_id", Long.class));

        // CATEGORY AND VENDOR DETAILS

        value.setCategoryId(
                rs.getString("category_id"));

        value.setVendorId(
                rs.getString("vendor_id"));

        // COUPON DETAILS

        value.setName(
                rs.getString("name"));

        value.setCouponCode(
                rs.getString("coupon_code"));

        value.setCouponType(
                rs.getString("coupon_type"));

        value.setCompanyName(
                rs.getString("company_name"));

        value.setDescription(
                rs.getString("description"));

        value.setImage(
                rs.getString("image"));

        value.setDiscountDisplay(
                rs.getString("discount_display"));

        // DISCOUNT DETAILS

        value.setDiscountType(
                rs.getString("discount_type"));

        value.setDiscountValue(
                rs.getBigDecimal("discount_value"));

        value.setMinimumBookingAmount(
                rs.getBigDecimal("minimum_booking_amount"));

        value.setMaximumDiscount(
                rs.getBigDecimal("maximum_discount"));

        value.setOfferType(
                rs.getString("offer_type"));

        // VALIDITY DETAILS

        value.setValidFrom(
                rs.getObject("valid_from", LocalDateTime.class));

        value.setValidUntil(
                rs.getObject("valid_until", LocalDateTime.class));

        // USAGE DETAILS

        value.setUsageLimit(
                rs.getObject("usage_limit", Integer.class));

        value.setTotalUsage(
                rs.getObject("total_usage", Integer.class));

        // STATUS AND APPLICABILITY

        value.setCouponStatus(
                rs.getString("status"));

        value.setApplicability(
                rs.getString("applicability"));

        value.setEnabled(
                rs.getObject("enabled", Boolean.class));

        // AUDIT DETAILS

        value.setCreatedBy(
                rs.getString("created_by"));

        value.setUpdatedBy(
                rs.getString("updated_by"));

        value.setCreatedAt(
                rs.getObject("created_at", LocalDateTime.class));

        value.setUpdatedAt(
                rs.getObject("updated_at", LocalDateTime.class));

        value.setArchivedAt(
                rs.getObject("archived_at", LocalDateTime.class));

        return value;
    };
    public static final RowMapper<DiscountOffer> DISCOUNT_OFFER = (rs, rowNum) -> {
        DiscountOffer value = new DiscountOffer();
        value.setOfferId(rs.getObject("offer_id", Long.class));
        value.setOfferName(rs.getString("offer_name"));
        value.setOfferCode(rs.getString("offer_code"));
        value.setDescription(rs.getString("description"));
        value.setDiscountType(enumValue(DiscountType.class, rs.getString("discount_type")));
        value.setDiscountValue(rs.getBigDecimal("discount_value"));
        value.setValidFrom(rs.getObject("valid_from", LocalDateTime.class));
        value.setValidUntil(rs.getObject("valid_until", LocalDateTime.class));
        value.setApplicability(enumValue(ApplicabilityType.class, rs.getString("applicability")));
        value.setOfferStatus(enumValue(CampaignStatus.class, rs.getString("offer_status")));
        value.setEnabled(rs.getObject("enabled", Boolean.class));
        value.setArchivedAt(rs.getObject("archived_at", LocalDateTime.class));
        value.setCreatedBy(rs.getString("created_by"));
        value.setUpdatedBy(rs.getString("updated_by"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<PromoCode> PROMO_CODE = (rs, rowNum) -> {
        PromoCode value = new PromoCode();
        value.setPromoCodeId(rs.getObject("promo_code_id", Long.class));
        value.setPromoCode(rs.getString("promo_code"));
        value.setCampaignName(rs.getString("campaign_name"));
        value.setCampaignType(enumValue(PromoCampaignType.class, rs.getString("campaign_type")));
        value.setDescription(rs.getString("description"));
        value.setDiscountType(enumValue(DiscountType.class, rs.getString("discount_type")));
        value.setDiscountValue(rs.getBigDecimal("discount_value"));
        value.setValidFrom(rs.getObject("valid_from", LocalDateTime.class));
        value.setValidUntil(rs.getObject("valid_until", LocalDateTime.class));
        value.setApplicability(enumValue(ApplicabilityType.class, rs.getString("applicability")));
        value.setCampaignStatus(enumValue(CampaignStatus.class, rs.getString("campaign_status")));
        value.setEnabled(rs.getObject("enabled", Boolean.class));
        value.setArchivedAt(rs.getObject("archived_at", LocalDateTime.class));
        value.setCreatedBy(rs.getString("created_by"));
        value.setUpdatedBy(rs.getString("updated_by"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignCode> CAMPAIGN_CODE = (rs, rowNum) -> {
        CampaignCode value = new CampaignCode();
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setCampaignType(enumValue(CampaignType.class, rs.getString("campaign_type")));
        value.setReferenceId(rs.getObject("reference_id", Long.class));
        value.setCode(rs.getString("code"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignUsageLimit> CAMPAIGN_USAGE_LIMIT = (rs, rowNum) -> {
        CampaignUsageLimit value = new CampaignUsageLimit();
        value.setUsageLimitId(rs.getObject("usage_limit_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setPerUserLimit(rs.getObject("per_user_limit", Integer.class));
        value.setGlobalLimit(rs.getObject("global_limit", Integer.class));
        value.setMinimumOrderValue(rs.getBigDecimal("minimum_order_value"));
        value.setMaximumDiscount(rs.getBigDecimal("maximum_discount"));
        value.setVersion(rs.getObject("version", Long.class));
        value.setCreatedBy(rs.getString("created_by"));
        value.setUpdatedBy(rs.getString("updated_by"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignEvent> CAMPAIGN_EVENT = (rs, rowNum) -> {
        CampaignEvent value = new CampaignEvent();
        value.setCampaignEventId(rs.getObject("campaign_event_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setEventId(rs.getString("event_id"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignVendor> CAMPAIGN_VENDOR = (rs, rowNum) -> {
        CampaignVendor value = new CampaignVendor();
        value.setCampaignVendorId(rs.getObject("campaign_vendor_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setVendorId(rs.getString("vendor_id"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignRedemption> CAMPAIGN_REDEMPTION = (rs, rowNum) -> {
        CampaignRedemption value = new CampaignRedemption();
        value.setRedemptionId(rs.getObject("redemption_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setUserId(rs.getString("user_id"));
        value.setBookingId(rs.getString("booking_id"));
        value.setEventId(rs.getString("event_id"));
        value.setVendorId(rs.getString("vendor_id"));
        value.setEligibleOrderAmount(rs.getBigDecimal("eligible_order_amount"));
        value.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        value.setPayableAmount(rs.getBigDecimal("payable_amount"));
        value.setRedemptionStatus(enumValue(RedemptionStatus.class, rs.getString("redemption_status")));
        value.setReservedAt(rs.getObject("reserved_at", LocalDateTime.class));
        value.setReservationExpiresAt(rs.getObject("reservation_expires_at", LocalDateTime.class));
        value.setRedeemedAt(rs.getObject("redeemed_at", LocalDateTime.class));
        value.setReleasedAt(rs.getObject("released_at", LocalDateTime.class));
        value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignStatusHistory> CAMPAIGN_STATUS_HISTORY = (rs, rowNum) -> {
        CampaignStatusHistory value = new CampaignStatusHistory();
        value.setHistoryId(rs.getObject("history_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setPreviousStatus(enumValue(CampaignStatus.class, rs.getString("previous_status")));
        value.setNewStatus(enumValue(CampaignStatus.class, rs.getString("new_status")));
        value.setReason(rs.getString("reason"));
        value.setChangedBy(rs.getString("changed_by"));
        value.setChangedAt(rs.getObject("changed_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<ReferralTracking> REFERRAL_TRACKING = (rs, rowNum) -> {
        ReferralTracking value = new ReferralTracking();
        value.setReferralId(rs.getObject("referral_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setReferrerUserId(rs.getString("referrer_user_id"));
        value.setReferredUserId(rs.getString("referred_user_id"));
        value.setRedemptionId(rs.getObject("redemption_id", Long.class));
        value.setReferralStatus(enumValue(ReferralStatus.class, rs.getString("referral_status")));
        value.setRewardAmount(rs.getBigDecimal("reward_amount"));
        value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        value.setQualifiedAt(rs.getObject("qualified_at", LocalDateTime.class));
        value.setRewardedAt(rs.getObject("rewarded_at", LocalDateTime.class));
        value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return value;
    };

    public static final RowMapper<CampaignInteraction> CAMPAIGN_INTERACTION = (rs, rowNum) -> {
        CampaignInteraction value = new CampaignInteraction();
        value.setInteractionId(rs.getObject("interaction_id", Long.class));
        value.setCampaignId(rs.getObject("campaign_id", Long.class));
        value.setUserId(rs.getString("user_id"));
        value.setSessionId(rs.getString("session_id"));
        value.setInteractionType(enumValue(InteractionType.class, rs.getString("interaction_type")));
        value.setInteractedAt(rs.getObject("interacted_at", LocalDateTime.class));
        return value;
    };

    public VendorRegistrationDto<Vendor> toDto(Vendor vendor) {
        String name = hasText(vendor.getVendorName())
                ? vendor.getVendorName()
                : joinNames(vendor.getFirstName(), vendor.getLastName());
        return new VendorRegistrationDto<>(
                "VENDOR", vendor.getVendorId(), name, vendor);
    }

    public VendorRegistrationDto<StoreRegistration> toDto(
            StoreRegistration registration) {
        return new VendorRegistrationDto<>(
                "STORE",
                registration.getVendorId(),
                joinNames(registration.getFirstName(), registration.getLastName()),
                registration);
    }

    public VendorRegistrationDto<PlayVenueRegistration> toDto(
            PlayVenueRegistration registration) {
        return new VendorRegistrationDto<>(
                "PLAY_VENUE",
                registration.getVendorId(),
                registration.getContactName(),
                registration);
    }

    public VendorRegistrationDto<ActivityRegistration> toDto(
            ActivityRegistration registration) {
        return new VendorRegistrationDto<>(
                "ACTIVITY",
                registration.getVendorId(),
                registration.getContactName(),
                registration);
    }

    public VendorRegistrationDto<DiningRegistration> toDto(
            DiningRegistration registration) {
        return new VendorRegistrationDto<>(
                "DINING",
                registration.getVendorId(),
                registration.getVendorName(),
                registration);
    }

    public VendorRegistrationDto<EventsRegistrationEntity> toDto(
            EventsRegistrationEntity registration) {
        return new VendorRegistrationDto<>(
                "EVENTS",
                registration.getVendorId(),
                joinNames(registration.getFirstName(), registration.getLastName()),
                registration);
    }

    public List<DocumentVendorInfoDto> toVendorDtos(
            List<VendorRecordProjection> records) {
        Map<String, VendorRecordProjection> vendors = new TreeMap<>();
        for (VendorRecordProjection record : records) {
            if (record.getVendorId() == null
                    || record.getVendorName() == null
                    || record.getVendorName().isBlank()) {
                continue;
            }

            VendorRecordProjection current = vendors.get(record.getVendorId());
            if (current == null
                    || record.getNamePriority() < current.getNamePriority()) {
                vendors.put(record.getVendorId(), record);
            }
        }

        List<DocumentVendorInfoDto> result = new ArrayList<>();
        vendors.forEach((vendorId, record) -> result.add(
                new DocumentVendorInfoDto(
                        vendorId,
                        record.getVendorName())));
        return result;
    }

    public VendorDocumentDto toVendorDocumentDto(
            DocumentRecordProjection record,
            DocumentVendorInfoDto vendor) {
        return new VendorDocumentDto(
                record.getDocumentType() + ":" + record.getRecordId(),
                record.getVendorId(),
                vendor == null ? null : vendor.getVendorName(),
                record.getRecordId(),
                record.getDocumentType(),
                DocumentCategory.fromDocumentType(record.getDocumentType()).name(),
                record.getDocumentName(),
                record.getDocumentPath(),
                record.getVerificationStatus() == null
                        ? null : record.getVerificationStatus().name(),
                record.getRemarks(),
                record.getReadableAndComplete(),
                record.getBusinessDetailsMatch(),
                record.getWithinValidityPeriod(),
                record.getReviewerNotes(),
                record.getRejectionReason(),
                record.getReviewerId(),
                record.getReviewerName(),
                record.getReviewedAt());
    }

    private static DiningRegistration mapDining(
            ResultSet rs, int rowNum) throws SQLException {
        DiningRegistration dining = new DiningRegistration();
        dining.setCategoryId(rs.getString("category_id"));
        dining.setVendorId(rs.getString("vendor_id"));
        dining.setRegistrationType(rs.getString("registration_type"));
        dining.setVendorName(rs.getString("vendor_name"));
        dining.setVendorContact(rs.getString("vendor_contact"));
        dining.setVendorEmail(rs.getString("vendor_email"));
        dining.setBusinessName(rs.getString("business_name"));
        dining.setBusinessType(rs.getString("business_type"));
        dining.setAirConditioned(rs.getObject("air_conditioned", Boolean.class));
        dining.setBookingCharges(rs.getBigDecimal("booking_charges"));
        dining.setCity(rs.getString("city"));
        dining.setAddress(rs.getString("address"));
        dining.setState(rs.getString("state"));
        dining.setPinCode(rs.getString("pin_code"));
        dining.setDescription(rs.getString("description"));
        dining.setFoodPreference(rs.getString("food_preference"));
        dining.setBusinessLogo(rs.getString("business_logo"));
        dining.setAgreementAccepted(rs.getObject("agreement_accepted", Boolean.class));
        dining.setTermsAccepted(rs.getObject("terms_accepted", Boolean.class));
        dining.setPrivacyPolicyAccepted(
                rs.getObject("privacy_policy_accepted", Boolean.class));
        dining.setVendorStatus(enumValue(
                VendorStatus.class, rs.getString("vendor_status")));
        dining.setCreatedAt(dateTime(rs, "created_at"));
        dining.setUpdatedAt(dateTime(rs, "updated_at"));
        return dining;
    }

    private static EventsRegistrationEntity mapEvents(
            ResultSet rs, int rowNum) throws SQLException {
        EventsRegistrationEntity event = new EventsRegistrationEntity();
        event.setCategoryId(rs.getString("category_id"));
        event.setVendorId(rs.getString("vendor_id"));
        event.setFirstName(rs.getString("first_name"));
        event.setLastName(rs.getString("last_name"));
        event.setPhoneNumber(rs.getString("phone_number"));
        event.setEmail(rs.getString("email"));
        event.setRegistrationType(rs.getString("registration_type"));
        event.setEventName(rs.getString("event_name"));
        event.setTotalEventCapacity(
                rs.getObject("total_event_capacity", Integer.class));
        event.setEventDescription(rs.getString("event_description"));
        event.setEventLocation(rs.getString("event_location"));
        event.setCity(rs.getString("city"));
        event.setArea(rs.getString("area"));
        event.setState(rs.getString("state"));
        event.setPinCode(rs.getString("pin_code"));
        event.setLatitude(rs.getBigDecimal("latitude"));
        event.setLongitude(rs.getBigDecimal("longitude"));
        if (rs.getDate("start_date") != null) {
            event.setStartDate(rs.getDate("start_date").toLocalDate());
        }
        if (rs.getDate("end_date") != null) {
            event.setEndDate(rs.getDate("end_date").toLocalDate());
        }
        event.setTotalDays(rs.getObject("total_days", Integer.class));
        if (rs.getTime("event_start_time") != null) {
            event.setEventStartTime(rs.getTime("event_start_time").toLocalTime());
        }
        if (rs.getTime("event_end_time") != null) {
            event.setEventEndTime(rs.getTime("event_end_time").toLocalTime());
        }
        event.setAgreementAccepted(
                rs.getObject("agreement_accepted", Boolean.class));
        event.setVendorStatus(enumValue(
                VendorStatus.class, rs.getString("vendor_status")));
        event.setCreatedAt(dateTime(rs, "created_at"));
        event.setUpdatedAt(dateTime(rs, "updated_at"));
        return event;
    }

    private static VendorActionHistory mapHistory(
            ResultSet rs, int rowNum) throws SQLException {
        VendorActionHistory history = new VendorActionHistory();
        history.setHistoryId(rs.getLong("history_id"));
        history.setVendorId(rs.getString("vendor_id"));
        history.setCategory(enumValue(
                VendorCategory.class, rs.getString("category")));
        history.setAdminId(rs.getLong("admin_id"));
        history.setActionType(enumValue(
                VendorActionType.class, rs.getString("action_type")));
        history.setReason(enumValue(
                BlockReason.class, rs.getString("reason")));
        history.setInternalNotes(rs.getString("internal_notes"));
        history.setActionDate(dateTime(rs, "action_date"));
        history.setBlockStartDate(dateTime(rs, "block_start_date"));
        history.setBlockEndDate(dateTime(rs, "block_end_date"));
        history.setCreatedAt(dateTime(rs, "created_at"));
        history.setPayoutAmount(rs.getBigDecimal("payout_amount"));
        return history;
    }

    private static VendorBlockSettings mapSettings(
            ResultSet rs, int rowNum) throws SQLException {
        VendorBlockSettings settings = new VendorBlockSettings();
        settings.setSettingId(rs.getLong("setting_id"));
        VendorActionHistory history = new VendorActionHistory();
        history.setHistoryId(rs.getLong("history_id"));
        settings.setHistoryId(history);
        settings.setHideListings(rs.getBoolean("hide_listings"));
        settings.setStopNewBooking(rs.getBoolean("stop_new_booking"));
        settings.setHoldPendingPayouts(rs.getBoolean("hold_pending_payouts"));
        settings.setSendEmails(rs.getBoolean("send_emails"));
        settings.setCreatedAt(dateTime(rs, "created_at"));
        return settings;
    }

    private static VendorBooking mapBooking(
            ResultSet rs, int rowNum) throws SQLException {
        VendorBooking booking = new VendorBooking();
        booking.setBookingId(rs.getLong("booking_id"));
        booking.setVendorId(rs.getString("vendor_id"));
        booking.setCategory(enumValue(
                VendorCategory.class, rs.getString("category")));
        booking.setBookingStatus(rs.getString("booking_status"));
        booking.setBookingDate(dateTime(rs, "booking_date"));
        return booking;
    }

    private static VendorEarnings mapEarnings(
            ResultSet rs, int rowNum) throws SQLException {
        VendorEarnings earnings = new VendorEarnings();
        earnings.setEarningId(rs.getLong("earning_id"));
        earnings.setVendorId(rs.getString("vendor_id"));
        earnings.setCategory(enumValue(
                VendorCategory.class, rs.getString("category")));
        earnings.setBookingId(rs.getLong("booking_id"));
        earnings.setGrossAmount(rs.getBigDecimal("gross_amount"));
        earnings.setCommissionAmount(rs.getBigDecimal("commission_amount"));
        earnings.setNetEarning(rs.getBigDecimal("net_earning"));
        earnings.setPayoutStatus(enumValue(
                PayoutStatus.class, rs.getString("payout_status")));
        earnings.setEarningDate(dateTime(rs, "earning_date"));
        earnings.setPayoutDate(dateTime(rs, "payout_date"));
        earnings.setHeldByVendorBlock(rs.getBoolean("held_by_vendor_block"));
        return earnings;
    }

    private static VendorReview mapReview(
            ResultSet rs, int rowNum) throws SQLException {
        VendorReview review = new VendorReview();
        review.setReviewId(rs.getLong("review_id"));
        review.setVendorId(rs.getString("vendor_id"));
        review.setCategory(enumValue(
                VendorCategory.class, rs.getString("category")));
        review.setCustomerId(rs.getLong("customer_id"));
        review.setRatings(rs.getObject("ratings", Integer.class));
        review.setReviewComment(rs.getString("review_comment"));
        review.setReviewDate(dateTime(rs, "review_date"));
        return review;
    }

    private static VendorRecordProjection mapVendorRecord(
            ResultSet rs, int rowNum) throws SQLException {
        return new VendorRecordProjection(
                rs.getString("vendor_id"),
                rs.getString("vendor_name"),
                rs.getInt("name_priority"));
    }

    private static DocumentRecordProjection mapDocumentRecord(
            ResultSet resultSet, int rowNum) throws SQLException {
        String vendorId = resultSet.getString("vendor_id");
        long recordId = resultSet.getLong("record_id");
        Long nullableRecordId = resultSet.wasNull() ? null : recordId;
        String status = resultSet.getString("verification_status");
        return new DocumentRecordProjection(
                vendorId,
                nullableRecordId,
                resultSet.getString("document_type"),
                resultSet.getString("category"),
                resultSet.getString("document_name"),
                resultSet.getString("document_path"),
                status == null ? null : DocumentStatus.valueOf(status),
                resultSet.getString("remarks"),
                nullableBoolean(resultSet, "readable_and_complete"),
                nullableBoolean(resultSet, "business_details_match"),
                nullableBoolean(resultSet, "within_validity_period"),
                resultSet.getString("reviewer_notes"),
                resultSet.getString("rejection_reason"),
                resultSet.getString("reviewer_id"),
                resultSet.getString("reviewer_name"),
                toLocalDateTime(resultSet.getTimestamp("reviewed_at")));
    }

    private static VendorListingDto mapVendorListing(
            ResultSet rs, int rowNum) throws SQLException {
        VendorListingDto dto = new VendorListingDto();
        dto.setVendorId(rs.getString("vendor_id"));
        dto.setBusinessName(rs.getString("business_name"));
        dto.setCategory(VendorCategory.valueOf(rs.getString("category")));
        dto.setCity(rs.getString("city"));
        dto.setState(rs.getString("state"));
        dto.setVisible(rs.getBoolean("visible"));
        return dto;
    }

    private static VendorListingVisibilityDto mapVendorListingVisibility(
            ResultSet rs, int rowNum) throws SQLException {
        VendorListingVisibilityDto dto = new VendorListingVisibilityDto();
        dto.setVendorId(rs.getString("vendor_id"));
        dto.setCategory(VendorCategory.valueOf(rs.getString("category")));
        dto.setVendorStatus(VendorStatus.valueOf(rs.getString("vendor_status")));
        dto.setVisible(rs.getBoolean("visible"));
        dto.setMessage(rs.getString("message"));
        return dto;
    }

    private static LocalDateTime dateTime(
            ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private static Boolean nullableBoolean(
            ResultSet resultSet, String column) throws SQLException {
        boolean value = resultSet.getBoolean(column);
        return resultSet.wasNull() ? null : value;
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private static <E extends Enum<E>> E enumValue(
            Class<E> type, String value) {
        return value == null ? null : Enum.valueOf(type, value);
    }

    private String joinNames(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        String result = (first + " " + last).trim();
        return result.isEmpty() ? null : result;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
	
	    private ApplicationMapper() {}
    public static final RowMapper<HomepageSection> HOMEPAGE_SECTION = (rs, rowNum) -> {
        HomepageSection section = new HomepageSection();
        section.setId(rs.getObject("id", Long.class));
        section.setSectionKey(rs.getObject("section_key", String.class));
        section.setTitle(rs.getObject("title", String.class));
        section.setDescription(rs.getObject("description", String.class));
        section.setSectionType(rs.getObject("section_type", String.class));
        section.setDisplayType(rs.getObject("display_type", String.class));
        section.setPlatform(rs.getObject("platform", String.class));
        section.setEnabled(rs.getObject("enabled", Boolean.class));
        section.setDisplayOrder(rs.getObject("display_order", Integer.class));
        section.setItemCount(rs.getObject("item_count", Integer.class));
        section.setContentSource(rs.getObject("content_source", String.class));
        section.setConfiguration(rs.getObject("configuration", String.class));
        section.setCreatedBy(rs.getObject("created_by", String.class));
        section.setUpdatedBy(rs.getObject("updated_by", String.class));
        section.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        section.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
        return section;
    };
    public static void updateHomepageSection(HomepageSection section, HomepageSectionRequest request) {
        section.setSectionKey(request.getSectionKey().trim());
        section.setTitle(request.getTitle().trim());
        section.setDescription(request.getDescription());
        section.setSectionType(request.getSectionType().trim());
        section.setDisplayType(request.getDisplayType().trim());
        section.setPlatform(request.getPlatform().trim().toUpperCase(Locale.ROOT));
        section.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
        section.setDisplayOrder(request.getDisplayOrder() == null ? 0 : request.getDisplayOrder());
        section.setItemCount(request.getItemCount() == null ? 5 : request.getItemCount());
        section.setContentSource(request.getContentSource());
        section.setConfiguration(request.getConfiguration());
    }
    public static HomepageSectionResponse toHomepageSectionResponse(HomepageSection section) {
        HomepageSectionResponse response = new HomepageSectionResponse();
        response.setId(section.getId());
        response.setSectionKey(section.getSectionKey());
        response.setTitle(section.getTitle());
        response.setDescription(section.getDescription());
        response.setSectionType(section.getSectionType());
        response.setDisplayType(section.getDisplayType());
        response.setPlatform(section.getPlatform());
        response.setEnabled(section.getEnabled());
        response.setDisplayOrder(section.getDisplayOrder());
        response.setItemCount(section.getItemCount());
        response.setContentSource(section.getContentSource());
        response.setConfiguration(section.getConfiguration());
        response.setCreatedBy(section.getCreatedBy());
        response.setUpdatedBy(section.getUpdatedBy());
        response.setCreatedAt(section.getCreatedAt());
        response.setUpdatedAt(section.getUpdatedAt());
        return response;
    }

}
