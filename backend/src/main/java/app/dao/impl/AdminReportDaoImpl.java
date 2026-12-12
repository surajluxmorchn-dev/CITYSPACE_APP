package app.dao.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminReportDao;
import app.dao.CategoryCharts;
import app.dto.*;
import app.mapper.*;

@Repository
@PropertySource("classpath:sql.properties")
public class AdminReportDaoImpl implements AdminReportDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorSummaryRowMapper vendorSummaryMapper;

    @Autowired
    private VendorMonthlyTrendRowMapper monthlyMapper;

    @Autowired
    private BookingCategoryRowMapper categoryMapper;

    @Autowired
    private BookingStatusRowMapper statusMapper;

    @Autowired
    private TopVendorRowMapper topMapper;

    @Autowired
    private VendorSourceRowMapper sourceMapper;

    @Autowired
    private VendorDetailRowMapper detailsMapper;

    @Autowired
    private SalesSummaryRowMapper salesSummaryMapper;

    @Autowired
    private SalesCategoryRowMapper salesCategoryMapper;

    @Autowired
    private SalesItemRowMapper itemMapper;

    @Autowired
    private AvailableReportRowMapper availableMapper;

    // Common date range

    @Value("${admin.report.range.bounds}")
    private String dateBoundsSql;

    // Vendor Reports

    @Value("${admin.report.vendor.summary}")
    private String vendorSummarySql;

    @Value("${admin.report.vendor.history}")
    private String vendorHistorySql;

    @Value("${admin.report.vendor.monthly}")
    private String monthlyTrendSql;

    @Value("${admin.report.vendor.category}")
    private String categoryChartsSql;

    @Value("${admin.report.vendor.top}")
    private String topVendorsSql;

    @Value("${admin.report.vendor.source}")
    private String acquisitionSourcesSql;

    @Value("${admin.report.vendor.count}")
    private String vendorCountSql;

    @Value("${admin.report.vendor.details}")
    private String vendorDetailsSql;

    // Sales Reports

    @Value("${admin.report.sales.summary}")
    private String salesSummarySql;

    @Value("${admin.report.sales.category}")
    private String salesByCategorySql;

    @Value("${admin.report.sales.items}")
    private String salesItemsSql;

    // Download Reports

    @Value("${admin.report.booking.rows}")
    private String bookingRowsSql;

    @Value("${admin.report.user.rows}")
    private String userRowsSql;

    @Value("${admin.report.export.list}")
    private String availableReportsSql;

    @Value("${admin.report.export.insert}")
    private String saveExportSql;

    @Value("${admin.report.export.get}")
    private String downloadSql;

    private static final Set<String> SORT_FIELDS = Set.of(
            "vendorId",
            "vendorName",
            "category",
            "totalBookings",
            "totalEarningsInr",
            "fulfillmentRate",
            "cancellationRate",
            "rating"
    );

    private Object[] filterArgs(ReportFilter filter) {
        filter.validate();

        if (filter.startDate == null || filter.endDate == null) {
            throw new IllegalArgumentException(
                    "Resolve report dates before querying the dashboard");
        }

        return new Object[] {
                filter.startDate.atStartOfDay(),
                filter.endDate.plusDays(1).atStartOfDay(),
                filter.location,
                filter.vendorId
        };
    }

    private static void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "page must be 0 or greater and size must be between 1 and 100");
        }
    }

    @Override
    public Map<String, Object> dateBounds() {
        return jdbcTemplate.queryForMap(dateBoundsSql);
    }

    // Vendor summary and charts

    @Override
    public VendorSummaryResponse vendorSummary(ReportFilter filter) {
        return jdbcTemplate.queryForObject(
                vendorSummarySql,
                vendorSummaryMapper,
                filterArgs(filter)
        );
    }

    @Override
    public List<Map<String, Object>> vendorHistory(ReportFilter filter) {
        return jdbcTemplate.queryForList(
                vendorHistorySql,
                filterArgs(filter)
        );
    }

    @Override
    public List<VendorMonthlyTrend> monthlyTrend(ReportFilter filter) {
        return jdbcTemplate.query(
                monthlyTrendSql,
                monthlyMapper,
                filterArgs(filter)
        );
    }

    @Override
    public CategoryCharts categoryCharts(ReportFilter filter) {
        ResultSetExtractor<CategoryCharts> extractor = rs -> {
            List<BookingCategoryRow> categories = new ArrayList<>();
            List<BookingStatusRow> statuses = new ArrayList<>();
            long totalBookings = 0L;

            while (rs.next()) {
                int rowNumber = categories.size();
                BookingCategoryRow category = categoryMapper.mapRow(rs, rowNumber);

                categories.add(category);
                statuses.add(statusMapper.mapRow(rs, rowNumber));
                totalBookings += category.getBookingCount();
            }

            BookingCategoryBreakdown breakdown = new BookingCategoryBreakdown();
            breakdown.setCategories(categories);
            breakdown.setTotalBookings(totalBookings);

            return new CategoryCharts(breakdown, statuses);
        };

        return jdbcTemplate.query(
                categoryChartsSql,
                extractor,
                filterArgs(filter)
        );
    }

    @Override
    public List<TopVendorRow> topVendors(ReportFilter filter) {
        return jdbcTemplate.query(
                topVendorsSql,
                topMapper,
                filterArgs(filter)
        );
    }

    @Override
    public List<VendorSourceRow> acquisitionSources(ReportFilter filter) {
        return jdbcTemplate.query(
                acquisitionSourcesSql,
                sourceMapper,
                filterArgs(filter)
        );
    }

    // Vendor Details pagination and sorting

    @Override
    @Transactional(readOnly = true)
    public VendorDetailsPage vendorDetails(
            ReportFilter filter,
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePage(page, size);

        if (sortBy == null || !SORT_FIELDS.contains(sortBy)
                || !("ASC".equalsIgnoreCase(direction)
                || "DESC".equalsIgnoreCase(direction))) {
            throw new IllegalArgumentException("Invalid vendor sort field or direction");
        }

        Object[] filters = filterArgs(filter);

        Long count = jdbcTemplate.queryForObject(
                vendorCountSql,
                Long.class,
                filters
        );
        long total = Objects.requireNonNull(count);

        String query = vendorDetailsSql
                + " ORDER BY " + sortBy + " " + direction.toUpperCase(Locale.ROOT)
                + ", v.vendor_id LIMIT ? OFFSET ?";

        List<Object> pageArgs = new ArrayList<>(Arrays.asList(filters));
        pageArgs.add(size);
        pageArgs.add((long) page * size);

        List<VendorDetailRow> items = jdbcTemplate.query(
                query,
                detailsMapper,
                pageArgs.toArray()
        );

        VendorDetailsPage result = new VendorDetailsPage();
        result.setItems(items);
        result.setPage(page);
        result.setSize(size);
        result.setTotalElements(total);
        result.setTotalPages(total / size + (total % size == 0 ? 0 : 1));

        return result;
    }

    @Override
    public List<VendorDetailRow> allVendorDetails(ReportFilter filter) {
        String query = vendorDetailsSql
                + " ORDER BY totalEarningsInr DESC, v.vendor_id";

        return jdbcTemplate.query(
                query,
                detailsMapper,
                filterArgs(filter)
        );
    }

    // Sales summary, categories and item performance

    @Override
    public SalesSummaryResponse salesSummary(ReportFilter filter) {
        return jdbcTemplate.queryForObject(
                salesSummarySql,
                salesSummaryMapper,
                filterArgs(filter)
        );
    }

    @Override
    public List<SalesCategoryRow> salesByCategory(ReportFilter filter) {
        return jdbcTemplate.query(
                salesByCategorySql,
                salesCategoryMapper,
                filterArgs(filter)
        );
    }

    @Override
    public List<SalesItemRow> salesItems(ReportFilter filter) {
        return jdbcTemplate.query(
                salesItemsSql,
                itemMapper,
                filterArgs(filter)
        );
    }

    // Export data and available reports

    @Override
    public List<Map<String, Object>> bookingRows(ReportFilter filter) {
        return jdbcTemplate.queryForList(
                bookingRowsSql,
                filterArgs(filter)
        );
    }

    @Override
    public List<Map<String, Object>> userRows(ReportFilter filter) {
        return jdbcTemplate.queryForList(
                userRowsSql,
                filterArgs(filter)
        );
    }

    @Override
    public List<AvailableReportRow> availableReports(
            ReportFilter filter,
            int page,
            int size) {

        filter.validate();
        validatePage(page, size);

        ReportKind kind = ReportKind.parse(filter.reportCategory);
        String category = kind == ReportKind.ALL ? null : kind.name();

        return jdbcTemplate.query(
                availableReportsSql,
                availableMapper,
                filter.startDate, filter.startDate,
                filter.endDate, filter.endDate,
                category, category,
                filter.location, filter.location,
                filter.vendorId, filter.vendorId,
                size, (long) page * size
        );
    }

    @Override
    public UUID saveExport(
            ReportFilter filter,
            ReportKind category,
            String format,
            byte[] payload) {

        filterArgs(filter);

        if (!("CSV".equals(format)
                || "XLSX".equals(format)
                || "PDF".equals(format))) {
            throw new IllegalArgumentException("format must be CSV, XLSX or PDF");
        }

        if (payload == null || payload.length == 0) {
            throw new IllegalArgumentException("Generated file is empty");
        }

        UUID id = UUID.randomUUID();

        jdbcTemplate.update(
                saveExportSql,
                id.toString(),
                category.name() + " Reports",
                category.name(),
                filter.startDate,
                filter.endDate,
                filter.location,
                filter.vendorId,
                format,
                payload
        );

        return id;
    }

    @Override
    public Optional<Map<String, Object>> download(UUID id) {
        return jdbcTemplate.queryForList(downloadSql, id.toString())
                .stream()
                .findFirst();
    }
}