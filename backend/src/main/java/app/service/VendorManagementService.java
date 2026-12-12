package app.service;

import java.time.LocalDateTime;
import java.util.List;

import app.dto.VendorActionHistoryDto;
import app.dto.VendorBlockRequestDto;
import app.dto.VendorDashboardDto;
import app.dto.VendorInfoDto;
import app.dto.VendorMonthlyReportDto;
import app.dto.VendorUnblockRequestDto;

import app.util.VendorCategory;
import app.util.VendorStatus;

public interface VendorManagementService {

    // 1. VENDOR DASHBOARD

    VendorDashboardDto getDashboard();

    // 2. VENDOR LIST, SEARCH AND STATUS FILTER

    List<VendorInfoDto> getVendors(
            String search,
            VendorStatus status);

    // 3. PARTICULAR VENDOR DETAILS

    VendorInfoDto getVendorById(
            String vendorId,
            VendorCategory category);

    // 4. BLOCK VENDOR

    VendorActionHistoryDto blockVendor(
            VendorBlockRequestDto request);

    // 5. UNBLOCK VENDOR

    VendorActionHistoryDto unblockVendor(
            VendorUnblockRequestDto request);

    // 6. ACTION HISTORY AND FILTER

    List<VendorActionHistoryDto> filterHistory(
            String search,
            String action,
            String reason,
            LocalDateTime startDate,
            LocalDateTime endDate);

    // 7. MONTHLY REPORT

    VendorMonthlyReportDto getMonthlyReport(
            int year,
            int month,
            String search);

    // 8. PARTICULAR VENDOR HISTORY

    List<VendorActionHistoryDto> getVendorHistory(
            String vendorId);
}