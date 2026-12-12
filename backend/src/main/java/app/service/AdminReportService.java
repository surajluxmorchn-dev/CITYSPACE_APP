package app.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import app.dto.*;

public interface AdminReportService {

    VendorDashboardResponse getVendorDashboard(
            ReportFilter filter);

    VendorSummaryResponse getVendorSummary(
            ReportFilter filter);

    List<VendorMonthlyTrend> getVendorMonthlyTrend(
            ReportFilter filter);

    VendorDetailsPage getVendorDetails(
            ReportFilter filter,
            int page,
            int size,
            String sortBy,
            String direction);

    SalesDashboardResponse getSalesDashboard(
            ReportFilter filter);

    SalesSummaryResponse getSalesSummary(
            ReportFilter filter);

    List<SalesItemRow> getSalesItems(
            ReportFilter filter);

    List<AvailableReportRow> getAvailableReports(
            ReportFilter filter,
            int page,
            int size);

    GeneratedReportResponse generateReport(
            GenerateReportRequest request);

    Map<String, Object> downloadReport(UUID id);
}