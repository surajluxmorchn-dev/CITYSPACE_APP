package app.dao;

import app.dto.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface AdminReportDao {
    Map<String, Object> dateBounds();
    VendorSummaryResponse vendorSummary(ReportFilter filter);
    List<Map<String, Object>> vendorHistory(ReportFilter filter);
    List<VendorMonthlyTrend> monthlyTrend(ReportFilter filter);
    CategoryCharts categoryCharts(ReportFilter filter);
    List<TopVendorRow> topVendors(ReportFilter filter);
    List<VendorSourceRow> acquisitionSources(ReportFilter filter);
    VendorDetailsPage vendorDetails(ReportFilter filter, int page, int size, String sortBy, String direction);
    List<VendorDetailRow> allVendorDetails(ReportFilter filter);
    SalesSummaryResponse salesSummary(ReportFilter filter);
    List<SalesCategoryRow> salesByCategory(ReportFilter filter);
    List<SalesItemRow> salesItems(ReportFilter filter);
    List<Map<String, Object>> bookingRows(ReportFilter filter);
    List<Map<String, Object>> userRows(ReportFilter filter);
    List<AvailableReportRow> availableReports(ReportFilter filter, int page, int size);
    UUID saveExport(ReportFilter filter, ReportKind category, String format, byte[] payload);
    Optional<Map<String, Object>> download(UUID id);
}