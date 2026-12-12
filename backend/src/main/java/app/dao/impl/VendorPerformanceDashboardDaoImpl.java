package app.dao.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorPerformanceDashboardDao;
import app.util.VendorCategory;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorPerformanceDashboardDaoImpl
        implements VendorPerformanceDashboardDao {

    private final NamedParameterJdbcTemplate jdbc;

    // ============================================
    // SQL QUERIES
    // ============================================

    @Value("${performance.vendor.dining}")
    private String diningQuery;

    @Value("${performance.vendor.events}")
    private String eventsQuery;

    @Value("${performance.vendor.activity}")
    private String activityQuery;

    @Value("${performance.vendor.play}")
    private String playQuery;

    @Value("${performance.vendor.store}")
    private String storeQuery;

    @Value("${performance.booking.daily}")
    private String bookingQuery;

    @Value("${performance.rating.daily}")
    private String ratingQuery;

    @Value("${performance.earnings.daily}")
    private String earningsQuery;

    // ============================================
    // CONSTRUCTOR
    // ============================================

    public VendorPerformanceDashboardDaoImpl(
            NamedParameterJdbcTemplate jdbc) {

        this.jdbc = jdbc;
    }

    // ============================================
    // VENDOR KEY
    // ============================================

    private record VendorKey(
            String vendorId,
            VendorCategory category) {
    }

    // ============================================
    // DAILY KEY
    // ============================================

    private record DailyKey(
            VendorKey vendorKey,
            LocalDate day) {
    }

    // ============================================
    // VENDOR INFORMATION
    // ============================================

    private record VendorInfo(
            String vendorId,
            String vendorName,
            String businessName,
            VendorCategory category) {
    }

    // ============================================
    // PERFORMANCE METRICS
    // ============================================

    private static class Metrics {

        long bookings = 0;

        long completed = 0;

        long cancelled = 0;

        long[] stars = new long[5];

        BigDecimal earnings = BigDecimal.ZERO;
    }

    // ============================================
    // FIND DAILY PERFORMANCE
    // ============================================

    @Override
    public List<Daily> findDaily(
            LocalDate start,
            LocalDate end,
            VendorCategory category,
            String search,
            String vendorId) {

        // DATE VALIDATION

        if (start == null || end == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (start.isAfter(end)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        // SQL PARAMETERS

        MapSqlParameterSource params =
                new MapSqlParameterSource();

        params.addValue(
                "start",
                Timestamp.valueOf(start.atStartOfDay()),
                Types.TIMESTAMP);

        params.addValue(
                "end",
                Timestamp.valueOf(
                        end.plusDays(1).atStartOfDay()),
                Types.TIMESTAMP);

        params.addValue(
                "category",
                category == null ? null : category.name(),
                Types.VARCHAR);

        params.addValue(
                "search",
                normalize(search),
                Types.VARCHAR);

        params.addValue(
                "vendorId",
                normalize(vendorId),
                Types.VARCHAR);

        // VENDOR INFORMATION MAP

        Map<VendorKey, VendorInfo> vendors =
                new LinkedHashMap<>();

        // DAILY PERFORMANCE MAP

        Map<DailyKey, Metrics> metricsMap =
                new LinkedHashMap<>();

        // STEP 1: DINING VENDORS

        if (category == null
                || category == VendorCategory.DINING) {

            loadVendors(
                    diningQuery,
                    params,
                    vendors);
        }

        // STEP 2: EVENTS VENDORS

        if (category == null
                || category == VendorCategory.EVENTS) {

            loadVendors(
                    eventsQuery,
                    params,
                    vendors);
        }

        if (category == null
                || category == VendorCategory.ACTIVITY) {

            loadVendors(
                    activityQuery,
                    params,
                    vendors);
        }

        if (category == null
                || category == VendorCategory.PLAY) {

            loadVendors(
                    playQuery,
                    params,
                    vendors);
        }

        if (category == null
                || category == VendorCategory.STORE) {

            loadVendors(
                    storeQuery,
                    params,
                    vendors);
        }

        // NO MATCHING VENDORS

        if (vendors.isEmpty()) {

            return List.of();
        }

        // STEP 3: BOOKING PERFORMANCE

        loadBookings(
                params,
                vendors,
                metricsMap);

        // STEP 4: RATING PERFORMANCE

        loadRatings(
                params,
                vendors,
                metricsMap);

        // STEP 5: EARNINGS PERFORMANCE

        loadEarnings(
                params,
                vendors,
                metricsMap);

        // STEP 6: MERGE ALL RESULTS

        return buildResult(
                vendors,
                metricsMap);
    }

    // ============================================
    // LOAD VENDOR DETAILS
    // ============================================

    private void loadVendors(
            String query,
            MapSqlParameterSource params,
            Map<VendorKey, VendorInfo> vendors) {

        jdbc.query(query, params, rs -> {

            String vendorId =
                    rs.getString("vendor_id");

            String vendorName =
                    rs.getString("vendor_name");

            String businessName =
                    rs.getString("business_name");

            VendorCategory category =
                    VendorCategory.valueOf(
                            rs.getString("category"));

            VendorKey key =
                    createVendorKey(
                            vendorId,
                            category);

            VendorInfo vendor =
                    new VendorInfo(
                            vendorId,
                            vendorName,
                            businessName,
                            category);

            vendors.putIfAbsent(key, vendor);
        });
    }

    // ============================================
    // LOAD BOOKING PERFORMANCE
    // ============================================

    private void loadBookings(
            MapSqlParameterSource params,
            Map<VendorKey, VendorInfo> vendors,
            Map<DailyKey, Metrics> metricsMap) {

        jdbc.query(bookingQuery, params, rs -> {

            VendorKey vendorKey =
                    createVendorKey(

                            rs.getString("vendor_id"),

                            VendorCategory.valueOf(
                                    rs.getString("category"))
                    );

            // IGNORE UNMATCHED VENDORS

            if (!vendors.containsKey(vendorKey)) {

                return;
            }

            LocalDate day =
                    rs.getObject(
                            "day",
                            LocalDate.class);

            DailyKey dailyKey =
                    new DailyKey(
                            vendorKey,
                            day);

            Metrics metrics =
                    metricsMap.computeIfAbsent(
                            dailyKey,
                            key -> new Metrics());

            metrics.bookings +=
                    rs.getLong("bookings");

            metrics.completed +=
                    rs.getLong("completed");

            metrics.cancelled +=
                    rs.getLong("cancelled");
        });
    }

    // ============================================
    // LOAD RATING PERFORMANCE
    // ============================================

    private void loadRatings(
            MapSqlParameterSource params,
            Map<VendorKey, VendorInfo> vendors,
            Map<DailyKey, Metrics> metricsMap) {

        jdbc.query(ratingQuery, params, rs -> {

            VendorKey vendorKey =
                    createVendorKey(

                            rs.getString("vendor_id"),

                            VendorCategory.valueOf(
                                    rs.getString("category"))
                    );

            if (!vendors.containsKey(vendorKey)) {

                return;
            }

            LocalDate day =
                    rs.getObject(
                            "day",
                            LocalDate.class);

            DailyKey dailyKey =
                    new DailyKey(
                            vendorKey,
                            day);

            Metrics metrics =
                    metricsMap.computeIfAbsent(
                            dailyKey,
                            key -> new Metrics());

            metrics.stars[0] += rs.getLong("s1");

            metrics.stars[1] += rs.getLong("s2");

            metrics.stars[2] += rs.getLong("s3");

            metrics.stars[3] += rs.getLong("s4");

            metrics.stars[4] += rs.getLong("s5");
        });
    }

    // ============================================
    // LOAD EARNINGS PERFORMANCE
    // ============================================

    private void loadEarnings(
            MapSqlParameterSource params,
            Map<VendorKey, VendorInfo> vendors,
            Map<DailyKey, Metrics> metricsMap) {

        jdbc.query(earningsQuery, params, rs -> {

            VendorKey vendorKey =
                    createVendorKey(

                            rs.getString("vendor_id"),

                            VendorCategory.valueOf(
                                    rs.getString("category"))
                    );

            if (!vendors.containsKey(vendorKey)) {

                return;
            }

            LocalDate day =
                    rs.getObject(
                            "day",
                            LocalDate.class);

            DailyKey dailyKey =
                    new DailyKey(
                            vendorKey,
                            day);

            Metrics metrics =
                    metricsMap.computeIfAbsent(
                            dailyKey,
                            key -> new Metrics());

            BigDecimal earnings =
                    rs.getBigDecimal("earnings");

            if (earnings != null) {

                metrics.earnings =
                        metrics.earnings.add(earnings);
            }
        });
    }

    // ============================================
    // BUILD FINAL DAILY RESPONSE
    // ============================================

    private List<Daily> buildResult(
            Map<VendorKey, VendorInfo> vendors,
            Map<DailyKey, Metrics> metricsMap) {

        List<Daily> result =
                new ArrayList<>();

        Set<VendorKey> processedVendors =
                new HashSet<>();

        // VENDORS WITH PERFORMANCE DATA

        for (Map.Entry<DailyKey, Metrics> entry
                : metricsMap.entrySet()) {

            DailyKey key =
                    entry.getKey();

            Metrics metrics =
                    entry.getValue();

            VendorInfo vendor =
                    vendors.get(key.vendorKey());

            if (vendor == null) {

                continue;
            }

            result.add(

                    new Daily(

                            vendor.vendorId(),

                            vendor.vendorName(),

                            vendor.businessName(),

                            vendor.category(),

                            key.day(),

                            metrics.bookings,

                            metrics.completed,

                            metrics.cancelled,

                            metrics.stars.clone(),

                            metrics.earnings
                    )
            );

            processedVendors.add(
                    key.vendorKey());
        }

        // VENDORS WITHOUT PERFORMANCE DATA

        for (Map.Entry<VendorKey, VendorInfo> entry
                : vendors.entrySet()) {

            VendorKey key =
                    entry.getKey();

            VendorInfo vendor =
                    entry.getValue();

            if (!processedVendors.contains(key)) {

                result.add(

                        new Daily(

                                vendor.vendorId(),

                                vendor.vendorName(),

                                vendor.businessName(),

                                vendor.category(),

                                null,

                                0L,

                                0L,

                                0L,

                                new long[5],

                                BigDecimal.ZERO
                        )
                );
            }
        }

        // SORT BY VENDOR ID, CATEGORY AND DATE

        result.sort(

                Comparator.comparing(
                        Daily::vendorId,
                        String.CASE_INSENSITIVE_ORDER)

                        .thenComparing(
                                Daily::category)

                        .thenComparing(
                                Daily::day,
                                Comparator.nullsFirst(
                                        Comparator.naturalOrder()))
        );

        return result;
    }

    // ============================================
    // CREATE VENDOR KEY
    // ============================================

    private VendorKey createVendorKey(
            String vendorId,
            VendorCategory category) {

        return new VendorKey(
                normalize(vendorId),
                category);
    }

    // ============================================
    // NORMALIZE SEARCH
    // ============================================

    private String normalize(String value) {

        return value == null || value.isBlank()

                ? null

                : value.trim()
                        .toLowerCase(Locale.ROOT);
    }
}