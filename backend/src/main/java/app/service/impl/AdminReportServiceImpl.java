package app.service.impl;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import app.dao.AdminReportDao;
import app.dao.CategoryCharts;

import app.dto.*;

import app.export.ExportFormat;
import app.export.ExportRows;
import app.export.ReportWriter;

import app.service.AdminReportService;

import app.exception.GlobalExceptionHandler.BadRequestException;
import app.exception.GlobalExceptionHandler.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class AdminReportServiceImpl
        implements AdminReportService {

    private final AdminReportDao adminReportDao;

    private final ReportWriter reportWriter;

    private final ObjectMapper objectMapper;

    public AdminReportServiceImpl(
            AdminReportDao adminReportDao,
            ReportWriter reportWriter,
            ObjectMapper objectMapper) {

        this.adminReportDao = adminReportDao;
        this.reportWriter = reportWriter;
        this.objectMapper = objectMapper;
    }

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

    // ==================================================
    // VENDOR DASHBOARD
    // ==================================================

    @Override
    public VendorDashboardResponse getVendorDashboard(
            ReportFilter filter) {

        filter = resolveFilter(filter);

        VendorSummaryResponse summary =
                adminReportDao.vendorSummary(filter);

        List<Map<String, Object>> history =
                adminReportDao.vendorHistory(filter);

        List<VendorMonthlyTrend> monthlyTrend =
                adminReportDao.monthlyTrend(filter);

        CategoryCharts categoryCharts =
                adminReportDao.categoryCharts(filter);

        List<TopVendorRow> topVendors =
                adminReportDao.topVendors(filter);

        List<VendorSourceRow> acquisitionSources =
                adminReportDao.acquisitionSources(filter);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("summary", summary);

        response.put("vendorHistory", history);

        response.put("monthlyTrend", monthlyTrend);

        response.put("categoryCharts", categoryCharts);

        response.put("topVendors", topVendors);

        response.put(
                "acquisitionSources",
                acquisitionSources
        );

        return objectMapper.convertValue(
                response,
                VendorDashboardResponse.class
        );
    }

    // ==================================================
    // VENDOR SUMMARY
    // ==================================================

    @Override
    public VendorSummaryResponse getVendorSummary(
            ReportFilter filter) {

        return adminReportDao.vendorSummary(
                resolveFilter(filter)
        );
    }

    // ==================================================
    // VENDOR MONTHLY TREND
    // ==================================================

    @Override
    public List<VendorMonthlyTrend> getVendorMonthlyTrend(
            ReportFilter filter) {

        return adminReportDao.monthlyTrend(
                resolveFilter(filter)
        );
    }

    // ==================================================
    // VENDOR DETAILS
    // ==================================================

    @Override
    public VendorDetailsPage getVendorDetails(
            ReportFilter filter,
            int page,
            int size,
            String sortBy,
            String direction) {

        filter = resolveFilter(filter);

        validatePagination(page, size);

        if (sortBy == null || sortBy.isBlank()) {

            sortBy = "totalEarningsInr";
        }

        if (direction == null || direction.isBlank()) {

            direction = "DESC";
        }

        direction = direction.trim()
                .toUpperCase(Locale.ROOT);

        validateSorting(sortBy, direction);

        return adminReportDao.vendorDetails(
                filter,
                page,
                size,
                sortBy,
                direction
        );
    }

    // ==================================================
    // SALES DASHBOARD
    // ==================================================

    @Override
    public SalesDashboardResponse getSalesDashboard(
            ReportFilter filter) {

        filter = resolveFilter(filter);

        SalesSummaryResponse summary =
                adminReportDao.salesSummary(filter);

        List<SalesCategoryRow> categories =
                adminReportDao.salesByCategory(filter);

        List<SalesItemRow> items =
                adminReportDao.salesItems(filter);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("summary", summary);

        response.put("salesByCategory", categories);

        response.put("salesItems", items);

        return objectMapper.convertValue(
                response,
                SalesDashboardResponse.class
        );
    }

    // ==================================================
    // SALES SUMMARY
    // ==================================================

    @Override
    public SalesSummaryResponse getSalesSummary(
            ReportFilter filter) {

        return adminReportDao.salesSummary(
                resolveFilter(filter)
        );
    }

    // ==================================================
    // SALES ITEM DETAILS
    // ==================================================

    @Override
    public List<SalesItemRow> getSalesItems(
            ReportFilter filter) {

        return adminReportDao.salesItems(
                resolveFilter(filter)
        );
    }

    // ==================================================
    // AVAILABLE REPORTS
    // ==================================================

    @Override
    public List<AvailableReportRow> getAvailableReports(
            ReportFilter filter,
            int page,
            int size) {

        if (filter == null) {

            filter = new ReportFilter();
        }

        validatePagination(page, size);

        filter.validate();

        return adminReportDao.availableReports(
                filter,
                page,
                size
        );
    }

    // ==================================================
    // GENERATE REPORT
    // ==================================================

    @Override
    @Transactional
    public GeneratedReportResponse generateReport(
            GenerateReportRequest request) {

        if (request == null) {

            throw new BadRequestException(
                    "Report request is required"
            );
        }

        Map<String, Object> requestValues =
                objectMapper.convertValue(
                        request,
                        new TypeReference<Map<String, Object>>() {}
                );

        // Extract export format

        Object formatValue =
                requestValues.remove("format");

        if (formatValue == null
                || formatValue.toString().isBlank()) {

            throw new BadRequestException(
                    "Export format is required"
            );
        }

        ExportFormat format;

        try {

            format = ExportFormat.parse(
                    formatValue.toString().trim()
            );

        } catch (IllegalArgumentException ex) {

            throw new BadRequestException(
                    "Format must be CSV, XLSX or PDF"
            );
        }

        // Convert request into report filter

        Map<String, Object> filterValues =
                new LinkedHashMap<>();

        filterValues.put(
                "startDate",
                requestValues.get("startDate")
        );

        filterValues.put(
                "endDate",
                requestValues.get("endDate")
        );

        filterValues.put(
                "location",
                requestValues.get("location")
        );

        filterValues.put(
                "vendorId",
                requestValues.get("vendorId")
        );

        filterValues.put(
                "reportCategory",
                requestValues.get("reportCategory")
        );

        ReportFilter filter =
                objectMapper.convertValue(
                        filterValues,
                        ReportFilter.class
                );

        filter = resolveFilter(filter);

        // Validate report category

        ReportKind reportKind;

        try {

            reportKind = ReportKind.parse(
                    filter.reportCategory
            );

        } catch (IllegalArgumentException ex) {

            throw new BadRequestException(
                    "Invalid report category"
            );
        }

        if (reportKind == ReportKind.ALL) {

            throw new BadRequestException(
                    "Select a specific report category"
            );
        }

        // Build report sections

        Map<String, List<Map<String, Object>>> sections =
                new LinkedHashMap<>();

        sections.put(
                "Report Filters",
                List.of(
                        ExportRows.filters(
                                filter,
                                reportKind
                        )
                )
        );

        switch (reportKind.name()) {

            case "VENDOR", "VENDORS" ->
                    buildVendorSections(
                            sections,
                            filter
                    );

            case "SALES" ->
                    buildSalesSections(
                            sections,
                            filter
                    );

            case "BOOKING", "BOOKINGS" ->
                    sections.put(
                            "Booking Details",
                            adminReportDao.bookingRows(filter)
                    );

            case "USER", "USERS" ->
                    sections.put(
                            "User Details",
                            adminReportDao.userRows(filter)
                    );

            default ->
                    throw new BadRequestException(
                            "Unsupported report category"
                    );
        }

        // Generate CSV / XLSX / PDF

        byte[] payload = reportWriter.write(
                format,
                sections
        );

        if (payload == null || payload.length == 0) {

            throw new IllegalStateException(
                    "Generated report file is empty"
            );
        }

        // Save report into database

        UUID reportId = adminReportDao.saveExport(
                filter,
                reportKind,
                format.name(),
                payload
        );

        String downloadUrl =
                "/api/admin/reports/exports/"
                        + reportId
                        + "/download";

        // Build generated report response

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", reportId);

        response.put(
                "reportCategory",
                reportKind.name()
        );

        response.put(
                "format",
                format.name()
        );

        response.put(
                "downloadUrl",
                downloadUrl
        );

        return objectMapper.convertValue(
                response,
                GeneratedReportResponse.class
        );
    }

    // ==================================================
    // BUILD VENDOR REPORT SECTIONS
    // ==================================================

    private void buildVendorSections(
            Map<String, List<Map<String, Object>>> sections,
            ReportFilter filter) {

        // Vendor summary

        sections.put(
                "Vendor Summary",
                ExportRows.vendorSummary(
                        adminReportDao.vendorSummary(filter)
                )
        );

        // Vendor history

        sections.put(
                "Vendor History",
                adminReportDao.vendorHistory(filter)
        );

        // Monthly trend

        sections.put(
                "Monthly Trend",
                adminReportDao.monthlyTrend(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );

        // Booking category and status charts

        CategoryCharts charts =
                adminReportDao.categoryCharts(filter);

        Map<String, Object> chartValues =
                objectMapper.convertValue(
                        charts,
                        new TypeReference<Map<String, Object>>() {}
                );

        sections.put(
                "Category Charts",
                List.of(chartValues)
        );

        // Top vendors

        sections.put(
                "Top Vendors",
                adminReportDao.topVendors(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );

        // Vendor acquisition sources

        sections.put(
                "Acquisition Sources",
                adminReportDao.acquisitionSources(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );

        // All vendor details

        sections.put(
                "Vendor Details",
                adminReportDao.allVendorDetails(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );
    }

    // ==================================================
    // BUILD SALES REPORT SECTIONS
    // ==================================================

    private void buildSalesSections(
            Map<String, List<Map<String, Object>>> sections,
            ReportFilter filter) {

        // Sales summary

        sections.put(
                "Sales Summary",
                ExportRows.salesSummary(
                        adminReportDao.salesSummary(filter)
                )
        );

        // Sales by category

        sections.put(
                "Sales By Category",
                adminReportDao.salesByCategory(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );

        // Sales item performance

        sections.put(
                "Sales Items",
                adminReportDao.salesItems(filter)
                        .stream()
                        .map(ExportRows::row)
                        .toList()
        );
    }

    // ==================================================
    // DOWNLOAD GENERATED REPORT
    // ==================================================

    @Override
    public Map<String, Object> downloadReport(UUID id) {

        if (id == null) {

            throw new BadRequestException(
                    "Report ID is required"
            );
        }

        return adminReportDao.download(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Report not found: " + id
                        )
                );
    }

    // ==================================================
    // RESOLVE REPORT FILTER
    // ==================================================

    private ReportFilter resolveFilter(
            ReportFilter filter) {

        if (filter == null) {

            filter = new ReportFilter();
        }

        filter.location = normalize(
                filter.location
        );

        filter.vendorId = normalize(
                filter.vendorId
        );

        if (filter.startDate == null
                || filter.endDate == null) {

            Map<String, Object> bounds =
                    adminReportDao.dateBounds();

            LocalDate minimumDate =
                    convertToLocalDate(
                            bounds.get("minDate")
                    );

            LocalDate maximumDate =
                    convertToLocalDate(
                            bounds.get("maxDate")
                    );

            if (filter.startDate == null) {

                filter.startDate =
                        minimumDate != null
                                ? minimumDate
                                : LocalDate.now()
                                        .withDayOfMonth(1);
            }

            if (filter.endDate == null) {

                filter.endDate =
                        maximumDate != null
                                ? maximumDate
                                : LocalDate.now();
            }
        }

        if (filter.startDate.isAfter(filter.endDate)) {

            throw new BadRequestException(
                    "Start date cannot be after end date"
            );
        }

        filter.validate();

        return filter;
    }

    // ==================================================
    // CONVERT DATABASE DATE
    // ==================================================

    private LocalDate convertToLocalDate(Object value) {

        if (value == null) {

            return null;
        }

        if (value instanceof LocalDate date) {

            return date;
        }

        if (value instanceof LocalDateTime dateTime) {

            return dateTime.toLocalDate();
        }

        if (value instanceof java.sql.Date sqlDate) {

            return sqlDate.toLocalDate();
        }

        if (value instanceof Timestamp timestamp) {

            return timestamp.toLocalDateTime()
                    .toLocalDate();
        }

        return LocalDate.parse(value.toString());
    }

    // ==================================================
    // VALIDATE PAGINATION
    // ==================================================

    private void validatePagination(
            int page,
            int size) {

        if (page < 0) {

            throw new BadRequestException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {

            throw new BadRequestException(
                    "Page size must be between 1 and 100"
            );
        }
    }

    // ==================================================
    // VALIDATE SORTING
    // ==================================================

    private void validateSorting(
            String sortBy,
            String direction) {

        if (!SORT_FIELDS.contains(sortBy)) {

            throw new BadRequestException(
                    "Invalid sort field: " + sortBy
            );
        }

        if (!"ASC".equals(direction)
                && !"DESC".equals(direction)) {

            throw new BadRequestException(
                    "Sort direction must be ASC or DESC"
            );
        }
    }

    // ==================================================
    // NORMALIZE FILTER
    // ==================================================

    private String normalize(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}