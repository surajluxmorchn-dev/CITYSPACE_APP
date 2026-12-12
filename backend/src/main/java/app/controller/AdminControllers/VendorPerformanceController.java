package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ApiResponseDto;
import app.dto.VendorPerformanceDto;
import app.dto.VendorPerformanceSummaryDto;
import app.dto.VendorPerformanceTrendDto;
import app.dto.VendorRatingBreakdownDto;

import app.service.VendorPerformanceService;
import app.util.VendorCategory;

@RestController
@RequestMapping("/api/admin/vendor-performance")
public class VendorPerformanceController {

    private final VendorPerformanceService service;

    public VendorPerformanceController(
            VendorPerformanceService service) {

        this.service = service;
    }

    // ============================================
    // 1. ALL VENDOR PERFORMANCE
    // ============================================

    @GetMapping
    public ResponseEntity<
            ApiResponseDto<List<VendorPerformanceDto>>>
            search(

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category,

            @RequestParam(
                    value = "search",
                    required = false)
            String search) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Performance results",

                        service.getVendorPerformance(

                                period,

                                year,

                                category,

                                search
                        )
                )
        );
    }

    // ============================================
    // 2. PARTICULAR VENDOR PERFORMANCE
    // ============================================

    @GetMapping("/{vendorId}/summary")
    public ResponseEntity<
            ApiResponseDto<VendorPerformanceDto>>
            summary(

            @PathVariable("vendorId")
            String vendorId,

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Vendor performance retrieved successfully",

                        service.getVendorSummary(

                                vendorId,

                                period,

                                year,

                                category
                        )
                )
        );
    }

    // ============================================
    // 3. PERFORMANCE SUMMARY
    // ============================================

    @GetMapping("/summary")
    public ResponseEntity<
            ApiResponseDto<VendorPerformanceSummaryDto>>
            getSummary(

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category,

            @RequestParam(
                    value = "search",
                    required = false)
            String search,

            @RequestParam(
                    value = "vendorId",
                    required = false)
            String vendorId) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Performance summary retrieved successfully",

                        service.getSummary(

                                period,

                                year,

                                category,

                                search,

                                vendorId
                        )
                )
        );
    }

    // ============================================
    // 4. PERFORMANCE TRENDS
    // ============================================

    @GetMapping("/trends")
    public ResponseEntity<
            ApiResponseDto<List<VendorPerformanceTrendDto>>>
            getTrends(

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category,

            @RequestParam(
                    value = "search",
                    required = false)
            String search,

            @RequestParam(
                    value = "vendorId",
                    required = false)
            String vendorId) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Performance trends retrieved successfully",

                        service.getTrends(

                                period,

                                year,

                                category,

                                search,

                                vendorId
                        )
                )
        );
    }

    // ============================================
    // 5. RATING BREAKDOWN
    // ============================================

    @GetMapping("/rating-breakdown")
    public ResponseEntity<
            ApiResponseDto<List<VendorRatingBreakdownDto>>>
            getRatingBreakdown(

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category,

            @RequestParam(
                    value = "search",
                    required = false)
            String search,

            @RequestParam(
                    value = "vendorId",
                    required = false)
            String vendorId) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Performance rating breakdown retrieved successfully",

                        service.getRatingBreakdown(

                                period,

                                year,

                                category,

                                search,

                                vendorId
                        )
                )
        );
    }

    // ============================================
    // 6. VENDOR LEADERBOARD
    // ============================================

    @GetMapping("/leaderboard")
    public ResponseEntity<
            ApiResponseDto<List<VendorPerformanceDto>>>
            getLeaderboard(

            @RequestParam(
                    value = "period",
                    defaultValue = "7D")
            String period,

            @RequestParam(
                    value = "year",
                    required = false)
            Integer year,

            @RequestParam(
                    value = "category",
                    required = false)
            VendorCategory category,

            @RequestParam(
                    value = "search",
                    required = false)
            String search,

            @RequestParam(
                    value = "sortBy",
                    defaultValue = "earnings")
            String sortBy,

            @RequestParam(
                    value = "sortDirection",
                    defaultValue = "DESC")
            String sortDirection) {

        return ResponseEntity.ok(

                ApiResponseDto.success(

                        "Performance leaderboard retrieved successfully",

                        service.getLeaderboard(

                                period,

                                year,

                                category,

                                search,

                                sortBy,

                                sortDirection
                        )
                )
        );
    }
}