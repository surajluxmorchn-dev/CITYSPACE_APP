package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorPerformanceDashboardDao;
import app.dao.VendorPerformanceDashboardDao.Daily;

import app.dto.VendorPerformanceDto;
import app.dto.VendorPerformanceSummaryDto;
import app.dto.VendorPerformanceTrendDto;
import app.dto.VendorRatingBreakdownDto;

import app.exception.GlobalException.BadRequestException;
import app.exception.GlobalException.NotFoundException;

import app.service.VendorPerformanceService;

import app.util.PerformanceStatus;
import app.util.VendorCategory;

@Service
@Transactional(readOnly = true)
public class VendorPerformanceServiceImpl
        implements VendorPerformanceService {

    private final VendorPerformanceDashboardDao dao;

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO;

    private static final BigDecimal HUNDRED =
            BigDecimal.valueOf(100);

    public VendorPerformanceServiceImpl(
            VendorPerformanceDashboardDao dao) {

        this.dao = dao;
    }

    // ============================================
    // DATE RANGE
    // ============================================

    private record Range(
            LocalDate start,
            LocalDate end,
            String period) {
    }

    // ============================================
    // UNIQUE VENDOR KEY
    // ============================================

    private record Key(
            String vendorId,
            VendorCategory category) {
    }

    // ============================================
    // PERFORMANCE TOTALS
    // ============================================

    private static class Totals {

        long bookings;

        long completed;

        long cancelled;

        long[] stars = new long[5];

        BigDecimal earnings = BigDecimal.ZERO;

        void add(Daily daily) {

            bookings += daily.bookings();

            completed += daily.completed();

            cancelled += daily.cancelled();

            if (daily.earnings() != null) {

                earnings = earnings.add(
                        daily.earnings());
            }

            if (daily.stars() != null) {

                for (int i = 0;
                        i < Math.min(5, daily.stars().length);
                        i++) {

                    stars[i] += daily.stars()[i];
                }
            }
        }

        long reviews() {

            return Arrays.stream(stars).sum();
        }

        BigDecimal rating() {

            long totalRating = 0;

            for (int i = 0; i < 5; i++) {

                totalRating += (i + 1) * stars[i];
            }

            return ratio(
                    totalRating,
                    reviews(),
                    1);
        }

        BigDecimal fulfillment() {

            return ratio(
                    completed,
                    bookings,
                    100);
        }

        BigDecimal cancellation() {

            return ratio(
                    cancelled,
                    bookings,
                    100);
        }
    }

    // ============================================
    // VENDOR AGGREGATION
    // ============================================

    private static class VendorAggregate {

        String vendorId;

        String vendorName;

        String businessName;

        VendorCategory category;

        Totals totals = new Totals();

        VendorAggregate(Daily daily) {

            this.vendorId = daily.vendorId();

            this.vendorName = daily.vendorName();

            this.businessName = daily.businessName();

            this.category = daily.category();
        }
    }

    // ============================================
    // 1. PERIOD AND YEAR FILTER
    // ============================================

    private Range resolveRange(
            String period,
            Integer year) {

        LocalDate today = LocalDate.now(ZONE);

        String value = period == null
                || period.isBlank()

                ? "7D"

                : period.trim()
                        .toUpperCase(Locale.ROOT);

        boolean yearly = value.equals("YEAR")
                || value.equals("YEARLY")
                || value.equals("THIS_YEAR");

        if (year != null && !yearly) {

            throw new BadRequestException(
                    "Year filter is supported only for YEAR period");
        }

        return switch (value) {

            case "7D", "WEEKLY" ->

                    new Range(
                            today.minusDays(6),
                            today,
                            "7D");

            case "30D" ->

                    new Range(
                            today.minusDays(29),
                            today,
                            "30D");

            case "90D" ->

                    new Range(
                            today.minusDays(89),
                            today,
                            "90D");

            case "MONTH", "MONTHLY" ->

                    new Range(
                            today.withDayOfMonth(1),
                            today,
                            "MONTH");

            case "YEAR", "YEARLY", "THIS_YEAR" -> {

                int selectedYear = year == null

                        ? today.getYear()

                        : year;

                if (selectedYear < 1001
                        || selectedYear > today.getYear()) {

                    throw new BadRequestException(
                            "Invalid selected year");
                }

                LocalDate start =
                        LocalDate.of(selectedYear, 1, 1);

                LocalDate end =
                        selectedYear == today.getYear()

                        ? today

                        : LocalDate.of(
                                selectedYear, 12, 31);

                yield new Range(
                        start,
                        end,
                        "YEAR");
            }

            default -> throw new BadRequestException(
                    "Invalid period. Use 7D, 30D, 90D, MONTH or YEAR");
        };
    }

    // ============================================
    // 2. PREVIOUS PERIOD CALCULATION
    // ============================================

    private Range previousRange(Range current) {

        if ("YEAR".equals(current.period())) {

            return new Range(

                    current.start().minusYears(1),

                    current.end().minusYears(1),

                    "YEAR"
            );
        }

        if ("MONTH".equals(current.period())) {

            return new Range(

                    current.start().minusMonths(1),

                    current.end().minusMonths(1),

                    "MONTH"
            );
        }

        long days = ChronoUnit.DAYS.between(

                current.start(),

                current.end()) + 1;

        return new Range(

                current.start().minusDays(days),

                current.start().minusDays(1),

                current.period()
        );
    }

    // ============================================
    // 3. FETCH DAILY DATA
    // ============================================

    private List<Daily> rows(
            Range range,
            VendorCategory category,
            String search,
            String vendorId) {

        return dao.findDaily(

                range.start(),

                range.end(),

                category,

                search,

                vendorId
        );
    }

    // ============================================
    // 4. RATIO CALCULATION
    // ============================================

    private static BigDecimal ratio(
            long numerator,
            long denominator,
            int multiplier) {

        if (denominator == 0) {

            return ZERO.setScale(2);
        }

        return BigDecimal.valueOf(numerator)

                .multiply(
                        BigDecimal.valueOf(multiplier))

                .divide(
                        BigDecimal.valueOf(denominator),
                        2,
                        RoundingMode.HALF_UP);
    }

    // ============================================
    // 5. GROWTH PERCENTAGE
    // ============================================

    private BigDecimal growth(
            BigDecimal current,
            BigDecimal previous) {

        if (previous == null
                || previous.compareTo(ZERO) == 0) {

            return null;
        }

        if (current == null) {

            current = ZERO;
        }

        return current.subtract(previous)

                .multiply(HUNDRED)

                .divide(
                        previous,
                        2,
                        RoundingMode.HALF_UP);
    }

    // ============================================
    // 6. PERFORMANCE STATUS
    // ============================================

    private PerformanceStatus calculateStatus(
            Totals totals) {

        if (totals.bookings == 0
                || totals.reviews() == 0) {

            return PerformanceStatus.UNCLASSIFIED;
        }

        BigDecimal rating =
                totals.rating();

        BigDecimal fulfillment =
                totals.fulfillment();

        BigDecimal cancellation =
                totals.cancellation();

        // TOP PERFORMANCE

        if (rating.compareTo(
                    new BigDecimal("4.5")) >= 0

                && fulfillment.compareTo(
                    new BigDecimal("90")) >= 0

                && cancellation.compareTo(
                    new BigDecimal("10")) <= 0) {

            return PerformanceStatus.TOP_PERFORMANCE;
        }

        // AVERAGE PERFORMANCE

        if (rating.compareTo(
                    new BigDecimal("3.0")) >= 0

                && fulfillment.compareTo(
                    new BigDecimal("70")) >= 0

                && cancellation.compareTo(
                    new BigDecimal("30")) <= 0) {

            return PerformanceStatus.AVERAGE;
        }

        return PerformanceStatus.NEEDS_IMPROVEMENT;
    }

    // ============================================
    // 7. AGGREGATE PARTICULAR VENDORS
    // ============================================

    private Map<Key, VendorAggregate> aggregate(
            List<Daily> data) {

        Map<Key, VendorAggregate> result =
                new LinkedHashMap<>();

        for (Daily daily : data) {

            Key key = new Key(

                    daily.vendorId(),

                    daily.category()
            );

            VendorAggregate vendor =
                    result.computeIfAbsent(

                            key,

                            value ->
                                    new VendorAggregate(daily)
                    );

            vendor.totals.add(daily);
        }

        return result;
    }

    // ============================================
    // 8. AGGREGATE ALL METRICS
    // ============================================

    private Totals aggregateTotals(
            List<Daily> data) {

        Totals totals = new Totals();

        data.forEach(totals::add);

        return totals;
    }

    // ============================================
    // 9. CONVERT TO PERFORMANCE DTO
    // ============================================

    private VendorPerformanceDto toDto(
            VendorAggregate vendor,
            Totals previous,
            Range range) {

        Totals current = vendor.totals;

        VendorPerformanceDto dto =
                new VendorPerformanceDto();

        dto.setVendorId(vendor.vendorId);

        dto.setVendorName(vendor.vendorName);

        dto.setBusinessName(vendor.businessName);

        dto.setCategory(vendor.category);

        dto.setTotalBookings(current.bookings);

        dto.setCompletedBookings(current.completed);

        dto.setCancelledBookings(current.cancelled);

        dto.setAverageRating(current.rating());

        dto.setTotalReviews(current.reviews());

        dto.setFulfillmentRate(
                current.fulfillment());

        dto.setCancellationRate(
                current.cancellation());

        dto.setTotalEarnings(current.earnings);

        dto.setPerformanceStatus(
                calculateStatus(current));

        dto.setPeriodStartDate(range.start());

        dto.setPeriodEndDate(range.end());

        dto.setCalculatedAt(
                LocalDateTime.now(ZONE));

        // EARNINGS GROWTH

        dto.setEarningsGrowthPercentage(

                growth(
                        current.earnings,
                        previous.earnings)
        );

        // BOOKINGS GROWTH

        dto.setBookingsGrowthPercentage(

                growth(
                        BigDecimal.valueOf(
                                current.bookings),

                        BigDecimal.valueOf(
                                previous.bookings))
        );

        // RATING GROWTH

        dto.setRatingGrowthPercentage(

                current.reviews() == 0

                        ? null

                        : growth(
                                current.rating(),
                                previous.rating())
        );

        // FULFILLMENT GROWTH

        dto.setFulfillmentGrowthPercentage(

                current.bookings == 0

                        ? null

                        : growth(
                                current.fulfillment(),
                                previous.fulfillment())
        );

        // CANCELLATION GROWTH

        dto.setCancellationGrowthPercentage(

                current.bookings == 0

                        ? null

                        : growth(
                                current.cancellation(),
                                previous.cancellation())
        );

        return dto;
    }

    // ============================================
    // 10. BUILD VENDOR PERFORMANCE LIST
    // ============================================

    private List<VendorPerformanceDto> buildVendors(
            Range range,
            VendorCategory category,
            String search,
            String vendorId) {

        List<Daily> currentData = rows(

                range,

                category,

                search,

                vendorId
        );

        List<Daily> previousData = rows(

                previousRange(range),

                category,

                search,

                vendorId
        );

        Map<Key, VendorAggregate> currentMap =
                aggregate(currentData);

        Map<Key, VendorAggregate> previousMap =
                aggregate(previousData);

        List<VendorPerformanceDto> result =
                new ArrayList<>();

        currentMap.forEach((key, vendor) -> {

            VendorAggregate previousVendor =
                    previousMap.get(key);

            Totals previousTotals =
                    previousVendor == null

                            ? new Totals()

                            : previousVendor.totals;

            result.add(

                    toDto(
                            vendor,
                            previousTotals,
                            range)
            );
        });

        return result;
    }

    // ============================================
    // 11. ALL VENDOR PERFORMANCE API
    // ============================================

    @Override
    public List<VendorPerformanceDto> getVendorPerformance(
            String period,
            Integer year,
            VendorCategory category,
            String search) {

        return getLeaderboard(

                period,

                year,

                category,

                search,

                "earnings",

                "DESC"
        );
    }

    // ============================================
    // 12. PARTICULAR VENDOR PERFORMANCE API
    // ============================================

    @Override
    public VendorPerformanceDto getVendorSummary(
            String vendorId,
            String period,
            Integer year,
            VendorCategory category) {

        if (vendorId == null
                || vendorId.isBlank()) {

            throw new BadRequestException(
                    "Vendor ID is required");
        }

        Range range =
                resolveRange(period, year);

        List<VendorPerformanceDto> vendors =
                buildVendors(

                        range,

                        category,

                        null,

                        vendorId.trim()
                );

        if (vendors.isEmpty()) {

            throw new NotFoundException(
                    "Vendor not found: " + vendorId);
        }

        if (vendors.size() > 1) {

            throw new BadRequestException(
                    "Specify vendor category");
        }

        return vendors.get(0);
    }

    // ============================================
    // 13. DASHBOARD SUMMARY API
    // ============================================

    @Override
    public VendorPerformanceSummaryDto getSummary(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId) {

        Range range =
                resolveRange(period, year);

        List<Daily> currentData = rows(

                range,

                category,

                search,

                vendorId
        );

        List<Daily> previousData = rows(

                previousRange(range),

                category,

                search,

                vendorId
        );

        Map<Key, VendorAggregate> vendors =
                aggregate(currentData);

        Totals current =
                aggregateTotals(currentData);

        Totals previous =
                aggregateTotals(previousData);

        long top = 0;

        long average = 0;

        long needsImprovement = 0;

        long unclassified = 0;

        for (VendorAggregate vendor : vendors.values()) {

            PerformanceStatus status =
                    calculateStatus(vendor.totals);

            switch (status) {

                case TOP_PERFORMANCE -> top++;

                case AVERAGE -> average++;

                case NEEDS_IMPROVEMENT ->
                        needsImprovement++;

                case UNCLASSIFIED -> unclassified++;
            }
        }

        VendorPerformanceSummaryDto dto =
                new VendorPerformanceSummaryDto();

        dto.setTotalVendors(
                (long) vendors.size());

        dto.setTopPerformers(top);

        dto.setAveragePerformers(average);

        dto.setNeedsImprovement(needsImprovement);

        dto.setUnclassifiedVendors(unclassified);

        dto.setTotalBookings(current.bookings);

        dto.setCompletedBookings(current.completed);

        dto.setCancelledBookings(current.cancelled);

        dto.setTotalReviews(current.reviews());

        dto.setAverageRating(current.rating());

        dto.setOverallFulfillmentRate(
                current.fulfillment());

        dto.setOverallCancellationRate(
                current.cancellation());

        dto.setTotalEarnings(current.earnings);

        // PREVIOUS PERIOD COMPARISON

        dto.setRatingGrowthPercentage(

                current.reviews() == 0

                        ? null

                        : growth(
                                current.rating(),
                                previous.rating())
        );

        dto.setFulfillmentGrowthPercentage(

                current.bookings == 0

                        ? null

                        : growth(
                                current.fulfillment(),
                                previous.fulfillment())
        );

        dto.setCancellationGrowthPercentage(

                current.bookings == 0

                        ? null

                        : growth(
                                current.cancellation(),
                                previous.cancellation())
        );

        dto.setBookingsGrowthPercentage(

                growth(

                        BigDecimal.valueOf(
                                current.bookings),

                        BigDecimal.valueOf(
                                previous.bookings))
        );

        dto.setEarningsGrowthPercentage(

                growth(
                        current.earnings,
                        previous.earnings)
        );

        return dto;
    }

    // ============================================
    // 14. TREND LABEL
    // ============================================

    private String trendLabel(
            LocalDate date,
            Range range) {

        if ("YEAR".equals(range.period())) {

            int quarter =
                    ((date.getMonthValue() - 1) / 3) + 1;

            return "Q" + quarter;
        }

        if ("90D".equals(range.period())) {

            long days = ChronoUnit.DAYS.between(

                    range.start(),

                    date
            );

            long week = (days / 7) + 1;

            return "Week " + week;
        }

        return date.toString();
    }

    // ============================================
    // 15. PERFORMANCE TRENDS API
    // ============================================

    @Override
    public List<VendorPerformanceTrendDto> getTrends(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId) {

        Range range =
                resolveRange(period, year);

        Map<String, Totals> trendMap =
                new LinkedHashMap<>();

        // INITIALIZE ALL PERIOD LABELS

        for (LocalDate date = range.start();

                !date.isAfter(range.end());

                date = date.plusDays(1)) {

            String label =
                    trendLabel(date, range);

            trendMap.putIfAbsent(

                    label,

                    new Totals()
            );
        }

        // AGGREGATE DAILY / WEEKLY / QUARTERLY

        List<Daily> data = rows(

                range,

                category,

                search,

                vendorId
        );

        for (Daily daily : data) {

            if (daily.day() == null) {

                continue;
            }

            String label =
                    trendLabel(daily.day(), range);

            Totals totals =
                    trendMap.computeIfAbsent(

                            label,

                            key -> new Totals()
                    );

            totals.add(daily);
        }

        List<VendorPerformanceTrendDto> result =
                new ArrayList<>();

        trendMap.forEach((label, totals) -> {

            VendorPerformanceTrendDto dto =
                    new VendorPerformanceTrendDto();

            dto.setPeriodLabel(label);

            dto.setTotalBookings(totals.bookings);

            dto.setCompletedBookings(totals.completed);

            dto.setCancelledBookings(totals.cancelled);

            dto.setEarnings(totals.earnings);

            dto.setAverageRating(totals.rating());

            dto.setFulfillmentRate(
                    totals.fulfillment());

            dto.setCancellationRate(
                    totals.cancellation());

            result.add(dto);
        });

        return result;
    }

    // ============================================
    // 16. RATING BREAKDOWN API
    // ============================================

    @Override
    public List<VendorRatingBreakdownDto> getRatingBreakdown(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId) {

        Range range =
                resolveRange(period, year);

        Totals totals = aggregateTotals(

                rows(
                        range,
                        category,
                        search,
                        vendorId)
        );

        long totalReviews =
                totals.reviews();

        List<VendorRatingBreakdownDto> result =
                new ArrayList<>();

        for (int star = 5; star >= 1; star--) {

            long count =
                    totals.stars[star - 1];

            BigDecimal percentage = ratio(

                    count,

                    totalReviews,

                    100
            );

            result.add(

                    new VendorRatingBreakdownDto(

                            star,

                            count,

                            percentage
                    )
            );
        }

        return result;
    }

    // ============================================
    // 17. PERFORMANCE STATUS RANK
    // ============================================

    private int statusRank(
            PerformanceStatus status) {

        return switch (status) {

            case TOP_PERFORMANCE -> 3;

            case AVERAGE -> 2;

            case NEEDS_IMPROVEMENT -> 1;

            case UNCLASSIFIED -> 0;
        };
    }

    // ============================================
    // 18. VENDOR LEADERBOARD API
    // ============================================

    @Override
    public List<VendorPerformanceDto> getLeaderboard(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String sortBy,
            String sortDirection) {

        Range range =
                resolveRange(period, year);

        String sortField =
                sortBy == null || sortBy.isBlank()

                ? "earnings"

                : sortBy.trim()
                        .toLowerCase(Locale.ROOT);

        Comparator<VendorPerformanceDto> comparator =
                switch (sortField) {

            case "earnings", "totalearnings" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getTotalEarnings);

            case "rating", "averagerating" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getAverageRating);

            case "bookings", "totalbookings" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getTotalBookings);

            case "reviews", "totalreviews" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getTotalReviews);

            case "fulfillment", "fulfillmentrate" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getFulfillmentRate);

            case "cancellation", "cancellationrate" ->

                    Comparator.comparing(
                            VendorPerformanceDto
                                    ::getCancellationRate);

            case "name", "vendorname" ->

                    Comparator.comparing(

                            VendorPerformanceDto
                                    ::getVendorName,

                            Comparator.nullsLast(
                                    String.CASE_INSENSITIVE_ORDER)
                    );

            case "status", "performancestatus" ->

                    Comparator.comparingInt(

                            vendor -> statusRank(
                                    vendor.getPerformanceStatus())
                    );

            default -> throw new BadRequestException(
                    "Invalid sortBy value");
        };

        String direction =
                sortDirection == null
                || sortDirection.isBlank()

                ? "DESC"

                : sortDirection.trim();

        if ("DESC".equalsIgnoreCase(direction)) {

            comparator = comparator.reversed();

        } else if (!"ASC".equalsIgnoreCase(direction)) {

            throw new BadRequestException(
                    "sortDirection must be ASC or DESC");
        }

        return buildVendors(

                range,

                category,

                search,

                null
        )

                .stream()

                .sorted(

                        comparator

                                .thenComparing(
                                        VendorPerformanceDto
                                                ::getVendorId)

                                .thenComparing(
                                        VendorPerformanceDto
                                                ::getCategory)
                )

                .toList();
    }
}