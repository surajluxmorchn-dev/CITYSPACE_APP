package app.controller.AdminControllers;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ApiResponseDto;
import app.dto.VendorActionHistoryDto;
import app.dto.VendorBlockRequestDto;
import app.dto.VendorDashboardDto;
import app.dto.VendorInfoDto;
import app.dto.VendorMonthlyReportDto;
import app.dto.VendorUnblockRequestDto;

import app.service.VendorManagementService;
import app.util.VendorCategory;
import app.util.VendorStatus;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/vendors")
public class VendorManagementController {

    private final VendorManagementService vendorService;

    public VendorManagementController(
            VendorManagementService vendorService) {

        this.vendorService = vendorService;
    }

    // ==========================================
    // 1. VENDOR DASHBOARD
    // Total Vendors
    // Currently Blocked Vendors
    // Actions This Month
    // ==========================================

    @GetMapping("/count")
    public ResponseEntity<ApiResponseDto<VendorDashboardDto>> getDashboard() {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendor dashboard retrieved successfully",
                vendorService.getDashboard()));
    }

    // ==========================================
    // 2. VENDOR LIST, SEARCH AND STATUS FILTER
    // Search by Vendor ID, Name, Business Name
    // Filter by ACTIVE and BLOCKED
    // ==========================================

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<VendorInfoDto>>> getAllVendors(

            @RequestParam(required = false) String search,

            @RequestParam(required = false) VendorStatus status) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendors retrieved successfully",
                vendorService.getVendors(search, status)));
    }

    // ==========================================
    // 3. PARTICULAR VENDOR DETAILS
    // Vendor Information
    // Account Status
    // Total Earnings
    // Pending Payout Amount
    // Listing Visibility
    // Booking Restriction
    // Payout Restriction
    // ==========================================

    @GetMapping("/{vendorId}")
    public ResponseEntity<ApiResponseDto<VendorInfoDto>> getVendorById(

            @PathVariable String vendorId,

            @RequestParam VendorCategory category) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendor details retrieved successfully",
                vendorService.getVendorById(
                        vendorId, category)));
    }

    // ==========================================
    // 4. BLOCK VENDOR
    // Update Vendor Status to BLOCKED
    // Automatically Hide All Listings
    // Automatically Stop New Bookings
    // Automatically Hold Pending Payouts
    // Save Block Settings
    // Save Action History
    // Send Email Notification if Enabled
    // ==========================================

    @PutMapping("/block")
    public ResponseEntity<ApiResponseDto<VendorActionHistoryDto>> blockVendor(

            @Valid @RequestBody VendorBlockRequestDto request) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendor blocked successfully",
                vendorService.blockVendor(request)));
    }

    // ==========================================
    // 5. UNBLOCK VENDOR
    // Update Vendor Status to ACTIVE
    // Automatically Show Listings
    // Automatically Enable New Bookings
    // Automatically Release Block-Held Payouts
    // Save Action History
    // Send Email Notification if Enabled
    // ==========================================

    @PutMapping("/unblock")
    public ResponseEntity<ApiResponseDto<VendorActionHistoryDto>> unblockVendor(

            @Valid @RequestBody VendorUnblockRequestDto request) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendor unblocked successfully",
                vendorService.unblockVendor(request)));
    }

    // ==========================================
    // 6. VENDOR ACTION HISTORY
    // Get All Block and Unblock History
    // Search by Vendor ID
    // Search by Vendor Name
    // Search by Business Name
    // Search by Month and Year
    // Search by Reason
    // Filter by BLOCKED and UNBLOCKED
    // Filter by Date and Time
    // ==========================================

    @GetMapping("/history")
    public ResponseEntity<ApiResponseDto<List<VendorActionHistoryDto>>> getAllHistory(

            @RequestParam(required = false) String search,

            @RequestParam(required = false) String action,

            @RequestParam(required = false) String reason,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Vendor action history retrieved successfully",
                vendorService.filterHistory(
                        search,
                        action,
                        reason,
                        startDate,
                        endDate)));
    }

    // ==========================================
    // 7. MONTHLY ACTION HISTORY REPORT
    // Filter by Month and Year
    // Search by Vendor ID, Name and Reason
    // Total Monthly Actions
    // Monthly Blocked Count
    // Monthly Unblocked Count
    // Monthly Action History
    // ==========================================

    @GetMapping("/history/monthly")
    public ResponseEntity<ApiResponseDto<VendorMonthlyReportDto>> monthlyReport(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(ApiResponseDto.success(
                "Monthly report retrieved successfully",
                vendorService.getMonthlyReport(year, month, search)));
    }
}
