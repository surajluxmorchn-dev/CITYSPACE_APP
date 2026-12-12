package app.controller.AdminControllers;

import app.dto.*;
import app.export.ExportFormat;
import app.service.AdminReportService;

//import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reports")
//@PreAuthorize("hasRole('ADMIN')")
public class ReportsController {

    @Autowired
    private AdminReportService service;

    @GetMapping("/vendors")
    public VendorDashboardResponse vendors(@ModelAttribute ReportFilter filter) {
        return service.getVendorDashboard(filter);
    }

    @GetMapping("/vendors/summary")
    public VendorSummaryResponse vendorSummary(@ModelAttribute ReportFilter filter) {
        return service.getVendorSummary(filter);
    }

    @GetMapping("/vendors/monthly-trend")
    public List<VendorMonthlyTrend> monthlyTrend(@ModelAttribute ReportFilter filter) {
        return service.getVendorMonthlyTrend(filter);
    }

    @GetMapping("/vendors/details")
    public VendorDetailsPage vendorDetails(
            @ModelAttribute ReportFilter filter,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "totalEarningsInr") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "DESC") String direction) {
        return service.getVendorDetails(filter, page, size, sortBy, direction);
    }

    @GetMapping("/sales")
    public SalesDashboardResponse sales(@ModelAttribute ReportFilter filter) {
        return service.getSalesDashboard(filter);
    }

    @GetMapping("/sales/summary")
    public SalesSummaryResponse salesSummary(@ModelAttribute ReportFilter filter) {
        return service.getSalesSummary(filter);
    }

    @GetMapping("/sales/items")
    public List<SalesItemRow> salesItems(@ModelAttribute ReportFilter filter) {
        return service.getSalesItems(filter);
    }

    @GetMapping({"/available", "/downloads"})
    public List<AvailableReportRow> availableReports(
            @ModelAttribute ReportFilter filter,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "25") int size) {
        return service.getAvailableReports(filter, page, size);
    }

    /** React/JSON clients: POST {startDate,endDate,location,vendorId,reportCategory,format}. */
    @PostMapping(value = "/exports", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GeneratedReportResponse> generateJson(@RequestBody GenerateReportRequest request) {
        return created(service.generateReport(request));
    }

    /** Plain HTML form / query-string clients. */
    @PostMapping(value = "/exports", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<GeneratedReportResponse> generateForm(@ModelAttribute GenerateReportRequest request) {
        return created(service.generateReport(request));
    }

    private static ResponseEntity<GeneratedReportResponse> created(GeneratedReportResponse result) {
        return ResponseEntity.created(URI.create(result.getDownloadUrl())).body(result);
    }

    @GetMapping("/exports/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        Map<String, Object> file = service.downloadReport(id);
        ExportFormat format = ExportFormat.parse(file.get("format").toString());
        byte[] bytes = (byte[]) file.get("payload");
        String filename = file.get("category") + "-" + id + "." + format.name().toLowerCase(Locale.ROOT);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(format.mime))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .contentLength(bytes.length)
                .body(bytes);
    }
}