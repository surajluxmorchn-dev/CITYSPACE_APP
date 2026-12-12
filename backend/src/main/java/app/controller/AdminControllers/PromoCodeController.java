package app.controller.AdminControllers;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.ApiResponseDto;
import app.dto.PromoCodeRequestDTO;
import app.dto.PromoCodeResponseDTO;
import app.dto.PromoCodeSummaryDTO;
import app.dto.PaginationResponseDTO;
import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusRequestDTO;
import app.dto.ReferralTrackingDTO;

import app.service.PromoCodeService;
import app.exception.GlobalExceptionHandler.BadRequestException;

@RestController
@Profile("local")
@RequestMapping("/api/admin/promo-codes")
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    public PromoCodeController(
            PromoCodeService promoCodeService) {

        this.promoCodeService = promoCodeService;
    }

    // ==================================================
    // CREATE PROMO CODE
    // ==================================================

    @PostMapping
    public ResponseEntity<ApiResponseDto<PromoCodeResponseDTO>>
            createPromoCode(

                    @Valid @RequestBody
                    PromoCodeRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateAdminId(adminId);

        PromoCodeResponseDTO response =
                promoCodeService.createPromoCode(
                        request,
                        adminId
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponseDto.success(
                                201,
                                "Promo code created successfully",
                                response
                        )
                );
    }

    // ==================================================
    // GET ALL PROMO CODES WITH FILTERS
    // ==================================================

    @GetMapping
    public ResponseEntity<ApiResponseDto<
            PaginationResponseDTO<PromoCodeResponseDTO>>>
            getPromoCodes(

                    @Valid @ModelAttribute
                    CampaignFilterDTO filter) {

        PaginationResponseDTO<PromoCodeResponseDTO> response =
                promoCodeService.getPromoCodes(filter);

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo codes fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET PROMO CODE BY ID
    // ==================================================

    @GetMapping("/{promoCodeId}")
    public ResponseEntity<ApiResponseDto<PromoCodeResponseDTO>>
            getPromoCode(

                    @PathVariable("promoCodeId")
                    Long promoCodeId) {

        validatePromoCodeId(promoCodeId);

        PromoCodeResponseDTO response =
                promoCodeService.getPromoCode(
                        promoCodeId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // UPDATE PROMO CODE
    // ==================================================

    @PutMapping("/{promoCodeId}")
    public ResponseEntity<ApiResponseDto<PromoCodeResponseDTO>>
            updatePromoCode(

                    @PathVariable("promoCodeId")
                    Long promoCodeId,

                    @Valid @RequestBody
                    PromoCodeRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validatePromoCodeId(promoCodeId);
        validateAdminId(adminId);

        PromoCodeResponseDTO response =
                promoCodeService.updatePromoCode(
                        promoCodeId,
                        request,
                        adminId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code updated successfully",
                        response
                )
        );
    }

    // ==================================================
    // UPDATE PROMO CODE STATUS
    // ==================================================

    @PatchMapping("/{promoCodeId}/status")
    public ResponseEntity<ApiResponseDto<Void>>
            updatePromoCodeStatus(

                    @PathVariable("promoCodeId")
                    Long promoCodeId,

                    @Valid @RequestBody
                    CampaignStatusRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validatePromoCodeId(promoCodeId);
        validateAdminId(adminId);

        promoCodeService.updatePromoCodeStatus(
                promoCodeId,
                request,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code status updated successfully",
                        null
                )
        );
    }

    // ==================================================
    // DELETE / ARCHIVE PROMO CODE
    // ==================================================

    @DeleteMapping("/{promoCodeId}")
    public ResponseEntity<ApiResponseDto<Void>>
            archivePromoCode(

                    @PathVariable("promoCodeId")
                    Long promoCodeId,

                    @RequestHeader("adminId")
                    String adminId) {

        validatePromoCodeId(promoCodeId);
        validateAdminId(adminId);

        promoCodeService.archivePromoCode(
                promoCodeId,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code archived successfully",
                        null
                )
        );
    }

    // ==================================================
    // PROMO CODE DASHBOARD SUMMARY
    // ==================================================

    @GetMapping("/summary")
    public ResponseEntity<ApiResponseDto<PromoCodeSummaryDTO>>
            getPromoCodeSummary() {

        PromoCodeSummaryDTO response =
                promoCodeService.getPromoCodeSummary();

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code summary fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET REFERRAL TRACKING DETAILS
    // ==================================================

    @GetMapping("/{promoCodeId}/referrals")
    public ResponseEntity<ApiResponseDto<List<ReferralTrackingDTO>>>
            getReferrals(

                    @PathVariable("promoCodeId")
                    Long promoCodeId) {

        validatePromoCodeId(promoCodeId);

        List<ReferralTrackingDTO> response =
                promoCodeService.getReferrals(
                        promoCodeId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Referral details fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // VALIDATE ADMIN ID
    // ==================================================

    private void validateAdminId(String adminId) {

        if (adminId == null || adminId.isBlank()) {

            throw new BadRequestException(
                    "Admin ID is required"
            );
        }
    }

    // ==================================================
    // VALIDATE PROMO CODE ID
    // ==================================================

    private void validatePromoCodeId(Long promoCodeId) {

        if (promoCodeId == null || promoCodeId <= 0) {

            throw new BadRequestException(
                    "Promo code ID must be greater than zero"
            );
        }
    }
}