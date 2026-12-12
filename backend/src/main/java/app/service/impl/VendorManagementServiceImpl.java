
package app.service.impl;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import app.dao.DiningRegistrationDao;
import app.dao.EventsRegistrationDao;
import app.dao.VendorActionHistoryDao;
import app.dao.VendorBlockSettingsDao;
import app.dao.VendorBookingDao;
import app.dao.VendorEarningsDao;
import app.dao.VendorRegistrationDao;
import app.dao.VendorReviewDao;
import app.dao.VendorStatusDao;
import app.dao.VendorRestrictionDao;

import app.dto.VendorActionHistoryDto;
import app.dto.VendorBlockRequestDto;
import app.dto.VendorDashboardDto;
import app.dto.VendorInfoDto;
import app.dto.VendorMonthlyReportDto;
import app.dto.VendorUnblockRequestDto;

import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.ActivityRegistration;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.VendorActionHistory;
import app.entity.VendorBlockSettings;

import app.event.VendorStatusEmailEvent;

import app.exception.GlobalException.BadRequestException;
import app.exception.GlobalException.ConflictException;
import app.exception.GlobalException.NotFoundException;

import app.service.VendorManagementService;

import app.util.BlockDuration;
import app.util.BlockReason;
import app.util.VendorActionType;
import app.util.VendorCategory;
import app.util.VendorStatus;

@Service
@Transactional(readOnly = true)
public class VendorManagementServiceImpl
        implements VendorManagementService {

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    private final DiningRegistrationDao diningDao;
    private final EventsRegistrationDao eventsDao;
    private final VendorRegistrationDao registrationDao;
    private final VendorActionHistoryDao historyDao;
    private final VendorBlockSettingsDao settingsDao;
    private final VendorBookingDao bookingDao;
    private final VendorEarningsDao earningsDao;
    private final VendorReviewDao reviewDao;
    private final VendorStatusDao statusDao;
    private final VendorRestrictionDao restrictionDao;

    private final ApplicationEventPublisher eventPublisher;

    // ==========================================
    // CONSTRUCTOR INJECTION
    // ==========================================

    public VendorManagementServiceImpl(
            DiningRegistrationDao diningDao,
            EventsRegistrationDao eventsDao,
            VendorRegistrationDao registrationDao,
            VendorActionHistoryDao historyDao,
            VendorBlockSettingsDao settingsDao,
            VendorBookingDao bookingDao,
            VendorEarningsDao earningsDao,
            VendorReviewDao reviewDao,
            VendorStatusDao statusDao,
            VendorRestrictionDao restrictionDao,
            ApplicationEventPublisher eventPublisher) {

        this.diningDao = diningDao;
        this.eventsDao = eventsDao;
        this.registrationDao = registrationDao;
        this.historyDao = historyDao;
        this.settingsDao = settingsDao;
        this.bookingDao = bookingDao;
        this.earningsDao = earningsDao;
        this.reviewDao = reviewDao;
        this.statusDao = statusDao;
        this.restrictionDao = restrictionDao;
        this.eventPublisher = eventPublisher;
    }

    // ==========================================
    // 1. VENDOR DASHBOARD
    // ==========================================

    @Override
    public VendorDashboardDto getDashboard() {

        List<VendorInfoDto> vendors = getBasicVendors();

        long totalVendors = vendors.size();
        long activeVendors = vendors.stream()
                .filter(v -> v.getVendorStatus() == VendorStatus.ACTIVE)
                .count();
        long currentlyBlocked = vendors.stream()
                .filter(v -> v.getVendorStatus() == VendorStatus.BLOCKED)
                .count();

        // CURRENT MONTH DATE RANGE

        YearMonth currentMonth =
                YearMonth.now(ZONE);

        LocalDateTime startDate =
                currentMonth.atDay(1).atStartOfDay();

        LocalDateTime endDate =
                currentMonth.plusMonths(1)
                        .atDay(1)
                        .atStartOfDay();

        // ACTIONS THIS MONTH

        Long actionsThisMonth =
                historyDao.countMonthlyActions(
                        startDate, endDate);

        return new VendorDashboardDto(
                totalVendors,
                activeVendors,
                currentlyBlocked,
                actionsThisMonth == null
                        ? 0L : actionsThisMonth);
    }

    // ==========================================
    // 2. VENDOR LIST, SEARCH AND STATUS FILTER
    // ==========================================

    @Override
    public List<VendorInfoDto> getVendors(
            String search,
            VendorStatus status) {

        String keyword = normalize(search);

        return getBasicVendors().stream()

                // STATUS FILTER

                .filter(v -> status == null
                        || v.getVendorStatus() == status)

                // SEARCH FILTER

                .filter(v -> keyword.isEmpty()

                        || contains(
                                v.getVendorId(), keyword)

                        || contains(
                                v.getVendorName(), keyword)

                        || contains(
                                v.getBusinessName(), keyword))

                // SORT BY VENDOR ID

                .sorted(Comparator.comparing(
                        VendorInfoDto::getVendorId))

                .toList();
    }

    // ==========================================
    // 3. PARTICULAR VENDOR DETAILS
    // ==========================================

    @Override
    public VendorInfoDto getVendorById(
            String vendorId,
            VendorCategory category) {

        validateVendor(vendorId, category);

        String id = vendorId.trim();

        VendorInfoDto vendor;

        vendor = switch (category) {
            case DINING -> diningDao.findByVendorId(id)
                    .map(this::toDiningInfo)
                    .orElseThrow(() -> new NotFoundException(
                            "Vendor not found: " + id));
            case EVENTS -> eventsDao.findByVendorId(id)
                    .map(this::toEventInfo)
                    .orElseThrow(() -> new NotFoundException(
                            "Vendor not found: " + id));
            case ACTIVITY -> registrationDao.findActivitiesByVendor(id)
                    .stream()
                    .findFirst()
                    .map(this::toActivityInfo)
                    .orElseThrow(() -> new NotFoundException(
                            "Vendor not found: " + id));
            case PLAY -> registrationDao.findPlayVenuesByVendor(id)
                    .stream()
                    .findFirst()
                    .map(this::toPlayInfo)
                    .orElseThrow(() -> new NotFoundException(
                            "Vendor not found: " + id));
            case STORE -> registrationDao.findStore(id)
                    .map(this::toStoreInfo)
                    .orElseThrow(() -> new NotFoundException(
                            "Vendor not found: " + id));
            case ALL -> throw new BadRequestException(
                    "A specific vendor category is required");
        };

        // TOTAL BOOKINGS

        Long totalBookings =
                bookingDao.countBookings(id);

        vendor.setTotalBookings(
                totalBookings == null
                        ? 0L : totalBookings);

        // TOTAL NET EARNINGS

        vendor.setTotalEarnings(
                zeroIfNull(
                        earningsDao.calculateTotalNetEarnings(id)));

        // AVERAGE RATING

        vendor.setAverageRating(
                zeroIfNull(
                        reviewDao.calculateAverageRating(id)));

        // DISPLAY THE PAYOUTS IN THEIR CURRENT STATUS

        boolean holdPendingPayouts =
                restrictionDao.isPayoutRestricted(id, category);

        vendor.setPendingPayoutAmount(
                holdPendingPayouts
                        ? zeroIfNull(
                                earningsDao.calculateBlockHeldAmount(
                                        id, category))
                        : zeroIfNull(
                                earningsDao.calculatePendingPayoutAmount(
                                        id, category)));

        // CHECK VENDOR STATUS

        boolean inactive =
                vendor.getVendorStatus()
                        != VendorStatus.ACTIVE;

        // LISTING VISIBILITY

        vendor.setHideListings(inactive);

        // BOOKING RESTRICTION

        vendor.setStopNewBooking(
                inactive
                || restrictionDao.isBookingRestricted(
                        id, category));

        // PAYOUT RESTRICTION

        vendor.setHoldPendingPayouts(holdPendingPayouts);

        return vendor;
    }

    // ==========================================
    // 4. BLOCK VENDOR
    // ==========================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VendorActionHistoryDto blockVendor(
            VendorBlockRequestDto request) {

        // VALIDATE REQUEST

        validateBlockRequest(request);

        String vendorId =
                request.getVendorId().trim();

        VendorCategory category =
                request.getCategory();

        // GET VENDOR DETAILS

        VendorInfoDto vendor =
                getVendorById(vendorId, category);

        // CHECK EXISTING STATUS

        if (vendor.getVendorStatus()
                == VendorStatus.BLOCKED) {

            throw new ConflictException(
                    "Vendor is already blocked");
        }

        if (vendor.getVendorStatus()
                != VendorStatus.ACTIVE) {

            throw new ConflictException(
                    "Only active vendors can be blocked");
        }

        // BLOCK START DATE

        LocalDateTime startDate =
                LocalDateTime.now(ZONE);

        // BLOCK END DATE

        LocalDateTime endDate =
                calculateBlockEnd(
                        startDate,
                        request.getDuration());

        // ======================================
        // UPDATE STATUS: ACTIVE -> BLOCKED
        // ======================================

        boolean updated =
                statusDao.changeStatus(
                        vendorId,
                        category,
                        VendorStatus.ACTIVE,
                        VendorStatus.BLOCKED);

        if (!updated) {

            throw new ConflictException(
                    "Unable to block vendor. Vendor status changed.");
        }

        // ======================================
        // CAPTURE PENDING PAYOUT AMOUNT
        // ======================================

        BigDecimal payoutAmount =
                zeroIfNull(
                        earningsDao.calculatePendingPayoutAmount(
                                vendorId, category));

        // ======================================
        // SAVE BLOCK ACTION HISTORY
        // ======================================

        VendorActionHistory history =
                new VendorActionHistory();

        history.setVendorId(vendorId);
        history.setCategory(category);
        history.setAdminId(request.getAdminId());
        history.setActionType(VendorActionType.BLOCKED);
        history.setReason(request.getReason());
        history.setInternalNotes(request.getInternalNotes());
        history.setActionDate(startDate);
        history.setBlockStartDate(startDate);
        history.setBlockEndDate(endDate);
        history.setCreatedAt(startDate);
        history.setPayoutAmount(payoutAmount);

        history = historyDao.save(history);

        // ======================================
        // SAVE BLOCK SETTINGS
        // ======================================

        VendorBlockSettings settings =
                new VendorBlockSettings();

        settings.setHistoryId(history);
        settings.setHideListings(true);
        settings.setStopNewBooking(true);
        settings.setHoldPendingPayouts(
                request.isHoldPendingPayouts());
        settings.setSendEmails(request.isSendEmails());
        settings.setCreatedAt(startDate);

        settingsDao.save(settings);

        // ======================================
        // AUTOMATIC HIDE ALL LISTINGS
        // ======================================

        // Vendor status is BLOCKED.
        // Customer listing queries must filter
        // vendor_status = 'ACTIVE'.

        // ======================================
        // STOP NEW BOOKINGS
        // ======================================

        restrictionDao.updateBookingRestriction(
                vendorId,
                category,
                true);

        // ======================================
        // ENABLE PAYOUT RESTRICTION
        // ======================================

        restrictionDao.updatePayoutRestriction(
                vendorId,
                category,
                request.isHoldPendingPayouts());

        // ======================================
        // HOLD PENDING PAYMENTS
        // PENDING -> HOLD
        // ======================================

        if (request.isHoldPendingPayouts()) {
            earningsDao.holdPaymentsOnBlock(
                    vendorId,
                    category);
        }

        // ======================================
        // AUTOMATIC BLOCK EMAIL EVENT
        // ======================================

        if (request.isSendEmails()) {

            eventPublisher.publishEvent(

                    new VendorStatusEmailEvent(
                            vendorId,
                            category,
                            "BLOCKED",
                            request.getReason().name(),
                            request.getAdminId(),
                            startDate,
                            endDate));
        }

        return toHistoryDto(history, vendor);
    }

    // ==========================================
    // 5. UNBLOCK VENDOR
    // ==========================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VendorActionHistoryDto unblockVendor(
            VendorUnblockRequestDto request) {

        // VALIDATE REQUEST

        validateUnblockRequest(request);

        String vendorId =
                request.getVendorId().trim();

        VendorCategory category =
                request.getCategory();

        // GET VENDOR DETAILS

        VendorInfoDto vendor =
                getVendorById(vendorId, category);

        // CHECK CURRENT STATUS

        if (vendor.getVendorStatus()
                != VendorStatus.BLOCKED) {

            throw new ConflictException(
                    "Only blocked vendors can be unblocked");
        }

        LocalDateTime now =
                LocalDateTime.now(ZONE);

        // ======================================
        // UPDATE STATUS: BLOCKED -> ACTIVE
        // ======================================

        boolean updated =
                statusDao.changeStatus(
                        vendorId,
                        category,
                        VendorStatus.BLOCKED,
                        VendorStatus.ACTIVE);

        if (!updated) {

            throw new ConflictException(
                    "Unable to unblock vendor. Vendor status changed.");
        }

        // ======================================
        // CAPTURE BLOCK-HELD PAYOUT AMOUNT
        // ======================================

        BigDecimal payoutAmount =
                zeroIfNull(
                        earningsDao.calculateBlockHeldAmount(
                                vendorId, category));

        // ======================================
        // SAVE UNBLOCK ACTION HISTORY
        // ======================================

        VendorActionHistory history =
                new VendorActionHistory();

        history.setVendorId(vendorId);
        history.setCategory(category);
        history.setAdminId(request.getAdminId());
        history.setActionType(VendorActionType.UNBLOCKED);
        history.setReason(BlockReason.OTHER);

        // UNBLOCK REASON AND INTERNAL NOTES

        String notes =
                "Unblock reason: "
                + request.getReason().trim();

        if (request.getInternalNotes() != null
                && !request.getInternalNotes().isBlank()) {

            notes += " | Admin notes: "
                    + request.getInternalNotes().trim();
        }

        history.setInternalNotes(notes);
        history.setActionDate(now);
        history.setCreatedAt(now);
        history.setPayoutAmount(payoutAmount);

        history = historyDao.save(history);

        // ======================================
        // AUTOMATIC SHOW LISTINGS
        // ======================================

        // Vendor status is ACTIVE.
        // Eligible listings become visible again.

        // ======================================
        // ENABLE NEW BOOKINGS
        // ======================================

        restrictionDao.updateBookingRestriction(
                vendorId,
                category,
                false);

        // ======================================
        // REMOVE PAYOUT RESTRICTION
        // ======================================

        restrictionDao.updatePayoutRestriction(
                vendorId,
                category,
                false);

        // ======================================
        // RELEASE BLOCK-HELD PAYMENTS
        // HOLD -> PENDING
        // ======================================

        earningsDao.releasePaymentsOnUnblock(
                vendorId,
                category);

        // ======================================
        // AUTOMATIC UNBLOCK EMAIL EVENT
        // ======================================

        if (request.isSendEmails()) {

            eventPublisher.publishEvent(

                    new VendorStatusEmailEvent(
                            vendorId,
                            category,
                            "UNBLOCKED",
                            request.getReason().trim(),
                            request.getAdminId(),
                            now,
                            null));
        }

        return toHistoryDto(history, vendor);
    }

    // ==========================================
    // 6. ACTION HISTORY AND FILTER
    // ==========================================

    @Override
    public List<VendorActionHistoryDto> filterHistory(
            String search,
            String action,
            String reason,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        // VALIDATE DATE RANGE

        validateDateRange(startDate, endDate);

        String keyword = normalize(search);
        String actionFilter = normalize(action);
        String reasonFilter = normalize(reason);

        // VALIDATE ACTION FILTER

        if (!actionFilter.isEmpty()
                && !actionFilter.equals("blocked")
                && !actionFilter.equals("unblocked")) {

            throw new BadRequestException(
                    "Action must be BLOCKED or UNBLOCKED");
        }

        // ======================================
        // GET VENDOR INFORMATION
        // ======================================

        Map<String, VendorInfoDto> vendorMap =
                getBasicVendors().stream()

                        .collect(Collectors.toMap(

                                v -> v.getCategory().name()
                                        + ":" + v.getVendorId(),

                                Function.identity(),

                                (first, second) -> first));

        // ======================================
        // RETRIEVE ACTION HISTORY
        // ======================================

        List<VendorActionHistory> histories;

        if (startDate != null && endDate != null) {

            histories = historyDao.findByDateRange(
                    startDate, endDate);

        } else {

            histories = historyDao.findAll();
        }

        // ======================================
        // APPLY FILTERS
        // ======================================

        return histories.stream()

                // ENTITY TO DTO

                .map(h -> toHistoryDto(
                        h,
                        vendorMap.get(
                                h.getCategory().name()
                                + ":" + h.getVendorId())))

                // SEARCH FILTER

                .filter(h -> keyword.isEmpty()

                        || contains(
                                h.getVendorId(), keyword)

                        || contains(
                                h.getVendorName(), keyword)

                        || contains(
                                h.getBusinessName(), keyword)

                        || contains(
                                h.getMonth(), keyword)

                        || contains(
                                String.valueOf(h.getYear()),
                                keyword)

                        || contains(
                                formatReason(h.getReason()),
                                keyword)

                        || contains(
                                h.getInternalNotes(), keyword))

                // ACTION FILTER

                .filter(h -> actionFilter.isEmpty()

                        || String.valueOf(h.getActionType())
                                .equalsIgnoreCase(actionFilter))

                // REASON FILTER

                .filter(h -> reasonFilter.isEmpty()

                        || contains(
                                formatReason(h.getReason()),
                                reasonFilter)

                        || contains(
                                h.getInternalNotes(),
                                reasonFilter))

                // START DATE FILTER

                .filter(h -> startDate == null

                        || (h.getActionDate() != null

                        && !h.getActionDate()
                                .isBefore(startDate)))

                // END DATE FILTER

                .filter(h -> endDate == null

                        || (h.getActionDate() != null

                        && h.getActionDate()
                                .isBefore(endDate)))

                // LATEST HISTORY FIRST

                .sorted(Comparator.comparing(
                        VendorActionHistoryDto::getActionDate,
                        Comparator.nullsLast(
                                Comparator.reverseOrder())))

                .toList();
    }

    // ==========================================
    // 7. MONTHLY HISTORY REPORT
    // ==========================================

    @Override
    public VendorMonthlyReportDto getMonthlyReport(
            int year,
            int month,
            String search) {

        // VALIDATE YEAR

        if (year < 1000 || year > 9998) {

            throw new BadRequestException(
                    "Invalid report year");
        }

        YearMonth selectedMonth;

        try {

            selectedMonth =
                    YearMonth.of(year, month);

        } catch (DateTimeException ex) {

            throw new BadRequestException(
                    "Invalid year or month");
        }

        // MONTH START DATE

        LocalDateTime startDate =
                selectedMonth.atDay(1)
                        .atStartOfDay();

        // NEXT MONTH START DATE

        LocalDateTime endDate =
                selectedMonth.plusMonths(1)
                        .atDay(1)
                        .atStartOfDay();

        // RETRIEVE MONTHLY HISTORY

        List<VendorActionHistoryDto> histories =
                filterHistory(
                        search,
                        null,
                        null,
                        startDate,
                        endDate);

        // BLOCKED COUNT

        long blockedCount =
                histories.stream()

                        .filter(h -> h.getActionType()
                                == VendorActionType.BLOCKED)

                        .count();

        // UNBLOCKED COUNT

        long unblockedCount =
                histories.stream()

                        .filter(h -> h.getActionType()
                                == VendorActionType.UNBLOCKED)

                        .count();

        // MONTH NAME

        String monthName =
                selectedMonth.getMonth()
                        .getDisplayName(
                                TextStyle.FULL,
                                Locale.ENGLISH);

        // RETURN MONTHLY REPORT

        return new VendorMonthlyReportDto(
                monthName,
                year,
                (long) histories.size(),
                blockedCount,
                unblockedCount,
                histories);
    }

    // ==========================================
    // 8. PARTICULAR VENDOR ACTION HISTORY
    // USED BY EMAIL NOTIFICATION LISTENER
    // ==========================================

    @Override
    public List<VendorActionHistoryDto> getVendorHistory(
            String vendorId) {

        // VALIDATE VENDOR ID

        if (vendorId == null || vendorId.isBlank()) {

            throw new BadRequestException(
                    "Vendor ID is required");
        }

        String id = vendorId.trim();

        // GET PARTICULAR DINING AND EVENTS VENDOR

        Map<String, VendorInfoDto> vendorMap =
                getBasicVendors().stream()

                        .filter(v -> id.equalsIgnoreCase(
                                v.getVendorId()))

                        .collect(Collectors.toMap(

                                v -> v.getCategory().name(),

                                Function.identity(),

                                (first, second) -> first));

        // RETRIEVE PARTICULAR VENDOR HISTORY

        List<VendorActionHistory> histories =
                historyDao.findByVendorId(id);

        // CONVERT ENTITY TO DTO

        return histories.stream()

                .map(history -> toHistoryDto(

                        history,

                        vendorMap.get(
                                history.getCategory().name())))

                // LATEST ACTION FIRST

                .sorted(Comparator.comparing(

                        VendorActionHistoryDto::getActionDate,

                        Comparator.nullsLast(
                                Comparator.reverseOrder())))

                .toList();
    }

    // ==========================================
    // PRIVATE METHOD: BASIC VENDOR LIST
    // ==========================================

    private List<VendorInfoDto> getBasicVendors() {

        List<VendorInfoDto> vendors =
                new ArrayList<>();

        // DINING VENDORS

        for (DiningRegistration dining
                : diningDao.findAll()) {

            vendors.add(toDiningInfo(dining));
        }

        // EVENTS VENDORS

        for (EventsRegistrationEntity event
                : eventsDao.findAll()) {

            vendors.add(toEventInfo(event));
        }

        Map<String, VendorInfoDto> additionalVendors =
                new LinkedHashMap<>();

        Map<String, ActivityRegistration> activitiesByVendor =
                registrationDao.findActivities(null).stream()
                        .collect(Collectors.toMap(
                                ActivityRegistration::getVendorId,
                                Function.identity(),
                                (first, second) -> first,
                                LinkedHashMap::new));

        for (ActivityRegistration activity
                : activitiesByVendor.values()) {
            VendorInfoDto vendor = toActivityInfo(activity);
            additionalVendors.putIfAbsent(
                    vendor.getCategory().name() + ":" + vendor.getVendorId(),
                    vendor);
        }

        Map<String, PlayVenueRegistration> playVenuesByVendor =
                registrationDao.findPlayVenues(null).stream()
                        .collect(Collectors.toMap(
                                PlayVenueRegistration::getVendorId,
                                Function.identity(),
                                (first, second) -> first,
                                LinkedHashMap::new));

        for (PlayVenueRegistration playVenue
                : playVenuesByVendor.values()) {
            VendorInfoDto vendor = toPlayInfo(playVenue);
            additionalVendors.putIfAbsent(
                    vendor.getCategory().name() + ":" + vendor.getVendorId(),
                    vendor);
        }

        for (StoreRegistration store
                : registrationDao.findStores(null)) {
            VendorInfoDto vendor = toStoreInfo(store);
            additionalVendors.putIfAbsent(
                    vendor.getCategory().name() + ":" + vendor.getVendorId(),
                    vendor);
        }

        vendors.addAll(additionalVendors.values());

        return vendors;
    }

    // ==========================================
    // PRIVATE METHOD: DINING VENDOR MAPPER
    // ==========================================

    private VendorInfoDto toDiningInfo(
            DiningRegistration dining) {

        VendorInfoDto dto =
                new VendorInfoDto();

        dto.setVendorId(dining.getVendorId());

        dto.setCategory(VendorCategory.DINING);

        dto.setVendorName(dining.getVendorName());

        dto.setBusinessName(dining.getBusinessName());

        dto.setEmail(dining.getVendorEmail());

        dto.setContactNumber(dining.getVendorContact());

        dto.setCity(dining.getCity());

        dto.setState(dining.getState());

        dto.setVendorStatus(dining.getVendorStatus());

        boolean inactive =
                dining.getVendorStatus()
                        != VendorStatus.ACTIVE;

        dto.setHideListings(inactive);

        dto.setStopNewBooking(inactive);

        dto.setHoldPendingPayouts(
                restrictionDao.isPayoutRestricted(
                        dining.getVendorId(), VendorCategory.DINING));

        return dto;
    }

    // ==========================================
    // PRIVATE METHOD: EVENTS VENDOR MAPPER
    // ==========================================

    private VendorInfoDto toEventInfo(
            EventsRegistrationEntity event) {

        VendorInfoDto dto =
                new VendorInfoDto();

        String firstName =
                event.getFirstName() == null
                        ? "" : event.getFirstName();

        String lastName =
                event.getLastName() == null
                        ? "" : event.getLastName();

        String fullName =
                (firstName + " " + lastName).trim();

        dto.setVendorId(event.getVendorId());

        dto.setCategory(VendorCategory.EVENTS);

        dto.setVendorName(fullName);

        dto.setBusinessName(event.getEventName());

        dto.setEmail(event.getEmail());

        dto.setContactNumber(event.getPhoneNumber());

        dto.setCity(event.getCity());

        dto.setState(event.getState());

        dto.setVendorStatus(event.getVendorStatus());

        boolean inactive =
                event.getVendorStatus()
                        != VendorStatus.ACTIVE;

        dto.setHideListings(inactive);

        dto.setStopNewBooking(inactive);

        dto.setHoldPendingPayouts(
                restrictionDao.isPayoutRestricted(
                        event.getVendorId(), VendorCategory.EVENTS));

        return dto;
    }

    private VendorInfoDto toActivityInfo(ActivityRegistration activity) {
        VendorInfoDto dto = new VendorInfoDto();
        dto.setVendorId(activity.getVendorId());
        dto.setCategory(VendorCategory.ACTIVITY);
        dto.setVendorName(activity.getContactName());
        dto.setBusinessName(activity.getActivityName());
        dto.setEmail(activity.getEmail());
        dto.setContactNumber(activity.getPhone());
        dto.setCity(activity.getLocationDetails());
        return applyCategoryStatus(dto);
    }

    private VendorInfoDto toPlayInfo(PlayVenueRegistration playVenue) {
        VendorInfoDto dto = new VendorInfoDto();
        dto.setVendorId(playVenue.getVendorId());
        dto.setCategory(VendorCategory.PLAY);
        dto.setVendorName(playVenue.getContactName());
        dto.setBusinessName(playVenue.getVenueName());
        dto.setEmail(playVenue.getEmail());
        dto.setContactNumber(playVenue.getPhone());
        dto.setCity(playVenue.getAddress());
        return applyCategoryStatus(dto);
    }

    private VendorInfoDto toStoreInfo(StoreRegistration store) {
        VendorInfoDto dto = new VendorInfoDto();
        dto.setVendorId(store.getVendorId());
        dto.setCategory(VendorCategory.STORE);
        dto.setVendorName(
                (store.getFirstName() == null ? "" : store.getFirstName())
                        + (store.getLastName() == null
                                || store.getLastName().isBlank()
                                ? "" : " " + store.getLastName()));
        dto.setBusinessName(store.getStoreName());
        dto.setEmail(store.getEmail());
        dto.setContactNumber(store.getPhoneNumber());
        dto.setCity(store.getCity());
        dto.setState(store.getState());
        return applyCategoryStatus(dto);
    }

    private VendorInfoDto applyCategoryStatus(VendorInfoDto vendor) {
        VendorCategory category = vendor.getCategory();
        VendorStatus status = statusDao.findStatus(
                vendor.getVendorId(), category)
                .orElseThrow(() -> new NotFoundException(
                        "Vendor not found: " + vendor.getVendorId()));
        boolean inactive = status != VendorStatus.ACTIVE;

        vendor.setVendorStatus(status);
        vendor.setHideListings(inactive);
        vendor.setStopNewBooking(inactive
                || restrictionDao.isBookingRestricted(
                        vendor.getVendorId(), category));
        vendor.setHoldPendingPayouts(
                restrictionDao.isPayoutRestricted(
                        vendor.getVendorId(), category));
        return vendor;
    }

    // ==========================================
    // PRIVATE METHOD: ACTION HISTORY DTO MAPPER
    // ==========================================

    private VendorActionHistoryDto toHistoryDto(
            VendorActionHistory history,
            VendorInfoDto vendor) {

        VendorActionHistoryDto dto =
                new VendorActionHistoryDto();

        // HISTORY INFORMATION

        dto.setHistoryId(history.getHistoryId());

        dto.setVendorId(history.getVendorId());

        dto.setCategory(history.getCategory());

        // ADMIN INFORMATION

        dto.setAdminId(history.getAdminId());

        // ACTION INFORMATION

        dto.setActionType(history.getActionType());

        dto.setReason(history.getReason());

        dto.setInternalNotes(history.getInternalNotes());

        dto.setActionDate(history.getActionDate());

        // BLOCK INFORMATION

        dto.setBlockStartDate(
                history.getBlockStartDate());

        dto.setBlockEndDate(
                history.getBlockEndDate());

        dto.setCreatedAt(history.getCreatedAt());

        // HISTORICAL PAYOUT AMOUNT

        dto.setPayoutAmount(history.getPayoutAmount());

        // VENDOR INFORMATION

        if (vendor != null) {

            dto.setVendorName(vendor.getVendorName());

            dto.setBusinessName(vendor.getBusinessName());
        }

        // MONTH AND YEAR

        if (history.getActionDate() != null) {

            dto.setMonth(
                    history.getActionDate()
                            .getMonth()
                            .getDisplayName(
                                    TextStyle.FULL,
                                    Locale.ENGLISH));

            dto.setYear(
                    history.getActionDate().getYear());
        }

        // PERMANENT BLOCK

        boolean permanent =
                history.getActionType()
                        == VendorActionType.BLOCKED

                && history.getBlockStartDate() != null

                && history.getBlockEndDate() == null;

        dto.setPermanent(permanent);

        // TOTAL BLOCK DAYS

        if (history.getBlockStartDate() != null
                && history.getBlockEndDate() != null) {

            long days = Duration.between(
                    history.getBlockStartDate(),
                    history.getBlockEndDate())
                    .toDays();

            dto.setBlockDays(days);
        }

        return dto;
    }

    // ==========================================
    // PRIVATE METHOD: CALCULATE BLOCK END DATE
    // ==========================================

    private LocalDateTime calculateBlockEnd(
            LocalDateTime startDate,
            BlockDuration duration) {

        if (duration == null) {

            throw new BadRequestException(
                    "Block duration is required");
        }

        return switch (duration) {

            case HOURS_24 ->
                    startDate.plusHours(24);

            case DAYS_7 ->
                    startDate.plusDays(7);

            case DAYS_30 ->
                    startDate.plusDays(30);

            case DAYS_90 ->
                    startDate.plusDays(90);

            case YEAR ->
                    startDate.plusYears(1);

            case UNTIL_FURTHER_NOTICE ->
                    null;
        };
    }

    // ==========================================
    // PRIVATE METHOD: BLOCK REQUEST VALIDATION
    // ==========================================

    private void validateBlockRequest(
            VendorBlockRequestDto request) {

        if (request == null) {

            throw new BadRequestException(
                    "Block request is required");
        }

        validateVendor(
                request.getVendorId(),
                request.getCategory());

        // ADMIN ID VALIDATION

        if (request.getAdminId() == null
                || request.getAdminId() <= 0) {

            throw new BadRequestException(
                    "Valid admin ID is required");
        }

        // REASON VALIDATION

        if (request.getReason() == null) {

            throw new BadRequestException(
                    "Block reason is required");
        }

        // DURATION VALIDATION

        if (request.getDuration() == null) {

            throw new BadRequestException(
                    "Block duration is required");
        }

        // MANDATORY RESTRICTIONS

        if (!request.isHideListings()
                || !request.isStopNewBooking()) {

            throw new BadRequestException(
                    "Listings must be hidden and new bookings stopped");
        }
    }

    // ==========================================
    // PRIVATE METHOD: UNBLOCK REQUEST VALIDATION
    // ==========================================

    private void validateUnblockRequest(
            VendorUnblockRequestDto request) {

        if (request == null) {

            throw new BadRequestException(
                    "Unblock request is required");
        }

        validateVendor(
                request.getVendorId(),
                request.getCategory());

        // ADMIN ID VALIDATION

        if (request.getAdminId() == null
                || request.getAdminId() <= 0) {

            throw new BadRequestException(
                    "Valid admin ID is required");
        }

        // UNBLOCK REASON VALIDATION

        if (request.getReason() == null
                || request.getReason().isBlank()) {

            throw new BadRequestException(
                    "Unblock reason is required");
        }
    }

    // ==========================================
    // PRIVATE METHOD: VENDOR VALIDATION
    // ==========================================

    private void validateVendor(
            String vendorId,
            VendorCategory category) {

        if (vendorId == null
                || vendorId.isBlank()) {

            throw new BadRequestException(
                    "Vendor ID is required");
        }

        if (category == null || category == VendorCategory.ALL) {

            throw new BadRequestException(
                    "Valid vendor category is required");
        }
    }

    // ==========================================
    // PRIVATE METHOD: DATE RANGE VALIDATION
    // ==========================================

    private void validateDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        if (startDate != null
                && endDate != null
                && !endDate.isAfter(startDate)) {

            throw new BadRequestException(
                    "End date must be after start date");
        }
    }

    // ==========================================
    // PRIVATE METHOD: FORMAT BLOCK REASON
    // ==========================================

    private String formatReason(
            BlockReason reason) {

        if (reason == null) {

            return "";
        }

        return reason.name().replace("_", " ");
    }

    // ==========================================
    // PRIVATE METHOD: NORMALIZE SEARCH
    // ==========================================

    private String normalize(String value) {

        return value == null

                ? ""

                : value.trim()
                        .toLowerCase(Locale.ROOT);
    }

    // ==========================================
    // PRIVATE METHOD: SEARCH MATCHING
    // ==========================================

    private boolean contains(
            String value,
            String keyword) {

        return value != null

                && value.toLowerCase(Locale.ROOT)
                        .replace("_", " ")
                        .contains(
                                keyword.replace("_", " "));
    }

    // ==========================================
    // PRIVATE METHOD: NULL AMOUNT HANDLING
    // ==========================================

    private BigDecimal zeroIfNull(
            BigDecimal amount) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }
}
