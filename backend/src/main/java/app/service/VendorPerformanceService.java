package app.service;

import java.util.List;

import app.dto.VendorPerformanceDto;
import app.dto.VendorPerformanceSummaryDto;
import app.dto.VendorPerformanceTrendDto;
import app.dto.VendorRatingBreakdownDto;

import app.util.VendorCategory;

public interface VendorPerformanceService {

    // 1. All vendor performance

    List<VendorPerformanceDto> getVendorPerformance(
            String period,
            Integer year,
            VendorCategory category,
            String search);

    // 2. Particular vendor performance

    VendorPerformanceDto getVendorSummary(
            String vendorId,
            String period,
            Integer year,
            VendorCategory category);

    // 3. Dashboard summary

    VendorPerformanceSummaryDto getSummary(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId);

    // 4. Performance trends

    List<VendorPerformanceTrendDto> getTrends(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId);

    // 5. Rating breakdown

    List<VendorRatingBreakdownDto> getRatingBreakdown(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String vendorId);

    // 6. Vendor leaderboard

    List<VendorPerformanceDto> getLeaderboard(
            String period,
            Integer year,
            VendorCategory category,
            String search,
            String sortBy,
            String sortDirection);
}