package app.controller.AdminControllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.ApiResponseDto;
import app.dto.CouponAdminResponse;
import app.dto.CouponRequest;
import app.dto.CouponCheckResponse;
import app.dto.CouponGenerateResponse;
import app.dto.CouponSummaryResponse;

import app.service.CouponManagementService;
import app.exception.InvalidCouponRequestException;

@RestController
@Profile("local")
@RequestMapping("/api/admin/coupons")
public class CouponManagementController {

    private final CouponManagementService couponManagementService;

    public CouponManagementController(
            CouponManagementService couponManagementService) {

        this.couponManagementService = couponManagementService;
    }

    // ==========================================
    // GET ALL COUPONS
    // ==========================================

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<CouponAdminResponse>>>
            getAllCoupons(

            @RequestParam(value = "search", required = false)
            String search,

            @RequestParam(value = "couponCode", required = false)
            String couponCode,

            @RequestParam(value = "couponName", required = false)
            String couponName,

            @RequestParam(value = "couponType", required = false)
            String couponType,

            @RequestParam(value = "couponStatus", required = false)
            String couponStatus,

            @RequestParam(value = "discountType", required = false)
            String discountType,

            @RequestParam(value = "fromDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(value = "toDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {

        List<CouponAdminResponse> response =
                couponManagementService.getAllCoupons(
                        search,
                        couponCode,
                        couponName,
                        couponType,
                        couponStatus,
                        discountType,
                        fromDate,
                        toDate
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupons retrieved successfully",
                        response
                )
        );
    }

    // ==========================================
    // GET COUPON BY ID
    // ==========================================

    @GetMapping("/{couponId}")
    public ResponseEntity<ApiResponseDto<CouponAdminResponse>>
            getCouponsById(

            @PathVariable("couponId") String couponId) {

        CouponAdminResponse response =
                couponManagementService.getCouponsById(
                        couponId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon details retrieved successfully",
                        response
                )
        );
    }

    // ==========================================
    // CREATE COUPON
    // ==========================================

    @PostMapping
    public ResponseEntity<ApiResponseDto<String>>
            createCoupon(

            @Valid @RequestBody CouponRequest request,

            @RequestHeader("adminId") String adminId) {

        validateAdminId(adminId);

        request.setCreatedBy(adminId);

        String couponCode =
                couponManagementService.createCoupon(
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponseDto.success(
                                201,
                                "Coupon created successfully",
                                couponCode
                        )
                );
    }

    // ==========================================
    // UPDATE COUPON
    // ==========================================

    @PutMapping("/{couponId}")
    public ResponseEntity<ApiResponseDto<CouponAdminResponse>>
            updateCoupon(

            @PathVariable("couponId") String couponId,

            @Valid @RequestBody CouponRequest request,

            @RequestHeader("adminId") String adminId) {

        validateAdminId(adminId);

        request.setCreatedBy(adminId);

        CouponAdminResponse response =
                couponManagementService.updateCoupon(
                        couponId,
                        request
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon updated successfully",
                        response
                )
        );
    }

    // ==========================================
    // UPDATE COUPON STATUS
    // ==========================================

    @PatchMapping("/{couponId}/status")
    public ResponseEntity<ApiResponseDto<Void>>
            updateCouponStatus(

            @PathVariable("couponId") String couponId,

            @RequestParam("status") String status,

            @RequestHeader("adminId") String adminId) {

        validateAdminId(adminId);

        String message =
                couponManagementService.updateCouponStatus(
                        couponId,
                        status
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        message,
                        null
                )
        );
    }

    // ==========================================
    // DELETE COUPON
    // ==========================================

    @DeleteMapping("/{couponId}")
    public ResponseEntity<ApiResponseDto<Void>>
            deleteCoupon(

            @PathVariable("couponId") String couponId,

            @RequestHeader("adminId") String adminId) {

        validateAdminId(adminId);

        boolean deleted =
                couponManagementService.deleteCoupon(
                        couponId,
                        adminId
                );

        if (!deleted) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            ApiResponseDto.failure(
                                    404,
                                    "Coupon not found"
                            )
                    );
        }

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon deleted successfully",
                        null
                )
        );
    }

    // ==========================================
    // GET COUPON SUMMARY
    // ==========================================

    @GetMapping("/summary")
    public ResponseEntity<ApiResponseDto<CouponSummaryResponse>>
            getCouponSummary() {

        CouponSummaryResponse response =
                couponManagementService.getCouponSummary();

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon summary retrieved successfully",
                        response
                )
        );
    }

    // ==========================================
    // CHECK COUPON CODE
    // ==========================================

    @GetMapping("/check-code")
    public ResponseEntity<ApiResponseDto<CouponCheckResponse>>
            checkCouponCode(

            @RequestParam("couponCode") String couponCode) {

        CouponCheckResponse response =
                couponManagementService.checkCouponCode(
                        couponCode
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        response.getMessage(),
                        response
                )
        );
    }

    // ==========================================
    // GENERATE COUPON CODE
    // ==========================================

    @GetMapping("/generate-code")
    public ResponseEntity<ApiResponseDto<CouponGenerateResponse>>
            generateCouponCode(

            @RequestParam(
                    value = "length",
                    defaultValue = "8"
            )
            int length) {

        String couponCode =
                couponManagementService.generateCouponCode(
                        length
                );

        CouponGenerateResponse response =
                new CouponGenerateResponse();

        response.setCouponCode(couponCode);

        response.setMessage(
                "Coupon code generated successfully"
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon code generated successfully",
                        response
                )
        );
    }

    // ==========================================
    // VALIDATE ADMIN ID
    // ==========================================

    private void validateAdminId(String adminId) {

        if (adminId == null || adminId.isBlank()) {

            throw new InvalidCouponRequestException(
                    "Admin ID is required"
            );
        }
    }
}