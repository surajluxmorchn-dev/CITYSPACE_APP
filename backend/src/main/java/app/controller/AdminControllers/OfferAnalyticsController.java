package app.controller.AdminControllers;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.*;
import app.util.CampaignType;
import app.service.OfferAnalyticsService;
import app.exception.GlobalExceptionHandler.BadRequestException;

@RestController
@RequestMapping("/api")
public class OfferAnalyticsController {

    private final OfferAnalyticsService offerAnalyticsService;

    public OfferAnalyticsController(OfferAnalyticsService offerAnalyticsService) {
        this.offerAnalyticsService = offerAnalyticsService;
    }

    // OFFER ANALYTICS DASHBOARD SUMMARY

    @GetMapping("/admin/offers/analytics/summary")
    public ResponseEntity<ApiResponseDto<OfferAnalyticsDTO>>
            getOfferAnalytics(

                    @RequestParam("from")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime from,

                    @RequestParam("until")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime until) {

        validateDateRange(from, until);

        OfferAnalyticsDTO response =
                offerAnalyticsService.getOfferAnalytics(from, until);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Offer analytics fetched successfully",
                response));
    }

    // CAMPAIGN PERFORMANCE

    @GetMapping("/admin/offers/analytics/campaign-performance")
    public ResponseEntity<ApiResponseDto<List<CampaignPerformanceDTO>>>
            getCampaignPerformance(

                    @RequestParam("from")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime from,

                    @RequestParam("until")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime until,

                    @RequestParam(
                            value = "type",
                            required = false)
                    CampaignType type) {

        validateDateRange(from, until);

        List<CampaignPerformanceDTO> response =
                offerAnalyticsService.getCampaignPerformance(
                        from, until, type);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Campaign performance fetched successfully",
                response));
    }

    // REDEMPTION REPORT

    @GetMapping("/admin/offers/analytics/redemptions")
    public ResponseEntity<ApiResponseDto<List<RedemptionResponseDTO>>>
            getRedemptionReport(

                    @RequestParam("from")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime from,

                    @RequestParam("until")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime until,

                    @RequestParam(
                            value = "type",
                            required = false)
                    CampaignType type,

                    @RequestParam(
                            value = "page",
                            defaultValue = "0")
                    int page,

                    @RequestParam(
                            value = "size",
                            defaultValue = "10")
                    int size) {

        validateDateRange(from, until);
        validatePagination(page, size);

        List<RedemptionResponseDTO> response =
                offerAnalyticsService.getRedemptionReport(
                        from, until, type, page, size);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Redemption report fetched successfully",
                response));
    }

    // DISCOUNT ANALYTICS

    @GetMapping("/admin/offers/analytics/discounts")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>>
            getDiscountAnalytics(

                    @RequestParam("from")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime from,

                    @RequestParam("until")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime until) {

        validateDateRange(from, until);

        OfferAnalyticsDTO analytics =
                offerAnalyticsService.getOfferAnalytics(from, until);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("totalDiscountGiven",
                analytics.getTotalDiscountGiven());

        response.put("currentMonthDiscount",
                analytics.getCurrentMonthDiscount());

        response.put("previousMonthDiscount",
                analytics.getPreviousMonthDiscount());

        response.put("discountGrowthPercentage",
                analytics.getDiscountGrowthPercentage());

        response.put("fromDate", from);
        response.put("toDate", until);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Discount analytics fetched successfully",
                response));
    }

    // CONVERSION RATE ANALYTICS

    @GetMapping("/admin/offers/analytics/conversion")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>>
            getConversionAnalytics(

                    @RequestParam("from")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime from,

                    @RequestParam("until")
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE_TIME)
                    LocalDateTime until) {

        validateDateRange(from, until);

        OfferAnalyticsDTO analytics =
                offerAnalyticsService.getOfferAnalytics(from, until);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("redemptionCount",
                analytics.getRedemptionCount());

        response.put("ordersUsingCoupons",
                analytics.getOrdersUsingCoupons());

        response.put("conversionRate",
                analytics.getConversionRate());

        response.put("conversionRateAvailable",
                analytics.getConversionRate() != null);

        response.put("fromDate", from);
        response.put("toDate", until);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Conversion analytics fetched successfully",
                response));
    }

    // MONTHLY GROWTH ANALYTICS

    @GetMapping("/admin/offers/analytics/monthly-growth")
    public ResponseEntity<ApiResponseDto<MonthlyGrowthDTO>>
            getMonthlyGrowth(

                    @RequestParam(
                            value = "type",
                            required = false)
                    CampaignType type) {

        MonthlyGrowthDTO response =
                offerAnalyticsService.getMonthlyGrowth(type);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Monthly growth fetched successfully",
                response));
    }

    // PROMO CODE ANALYTICS

    @GetMapping("/admin/promo-codes/analytics")
    public ResponseEntity<ApiResponseDto<MonthlyGrowthDTO>>
            getPromoCodeAnalytics() {

        MonthlyGrowthDTO response =
                offerAnalyticsService.getMonthlyGrowth(
                        CampaignType.PROMO_CODE);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Promo code analytics fetched successfully",
                response));
    }

    // EXPORT ANALYTICS CSV REPORT

    @GetMapping("/admin/offers/analytics/export")
    public ResponseEntity<byte[]> exportAnalytics(

            @RequestParam("from")
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam("until")
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime until,

            @RequestParam(
                    value = "type",
                    required = false)
            CampaignType type) {

        validateDateRange(from, until);

        String csvData =
                offerAnalyticsService.exportAnalytics(
                        from, until, type);

        byte[] fileContent =
                csvData.getBytes(StandardCharsets.UTF_8);

        String fileName = "offer-analytics.csv";

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(
                        MediaType.parseMediaType(
                                "text/csv;charset=UTF-8"))
                .contentLength(fileContent.length)
                .body(fileContent);
    }

    // RECORD CAMPAIGN VIEW OR CLICK

    @PostMapping("/offers/analytics/interactions")
    public ResponseEntity<ApiResponseDto<Void>>
            recordInteraction(

                    @Valid @RequestBody
                    CampaignInteractionRequestDTO request,

                    Principal principal) {

        String userId = null;

        if (principal != null) {

            userId = principal.getName();
        }

        offerAnalyticsService.recordInteraction(request, userId);

        return ResponseEntity.ok(ApiResponseDto.success(
                200,
                "Campaign interaction recorded successfully",
                null));
    }

    // VALIDATE DATE RANGE

    private void validateDateRange(
            LocalDateTime from,
            LocalDateTime until) {

        if (from == null || until == null) {

            throw new BadRequestException(
                    "From date and until date are required");
        }

        if (!until.isAfter(from)) {

            throw new BadRequestException(
                    "Until date must be after from date");
        }
    }

    // VALIDATE PAGINATION

    private void validatePagination(int page, int size) {

        if (page < 0) {

            throw new BadRequestException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {

            throw new BadRequestException(
                    "Page size must be between 1 and 100");
        }
    }
}