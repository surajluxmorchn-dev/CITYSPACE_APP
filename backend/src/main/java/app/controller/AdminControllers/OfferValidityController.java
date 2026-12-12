package app.controller.AdminControllers;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.ApiResponseDto;
import app.dto.CampaignFilterDTO;
import app.dto.ValidityResponseDTO;
import app.dto.ValiditySummaryDTO;
import app.dto.ValidityRequestDTO;
import app.dto.CampaignStatusHistoryDTO;

import app.util.CampaignType;
import app.service.OfferValidityService;
import app.exception.GlobalExceptionHandler.BadRequestException;

@RestController
@Profile("local")
@RequestMapping("/api/admin")
public class OfferValidityController {

    private final OfferValidityService offerValidityService;

    public OfferValidityController(
            OfferValidityService offerValidityService) {

        this.offerValidityService = offerValidityService;
    }

    // ==================================================
    // GET ALL CAMPAIGN VALIDITY DETAILS
    // ==================================================

    @GetMapping("/offers/validity")
    public ResponseEntity<ApiResponseDto<List<ValidityResponseDTO>>>
            getValidityCampaigns(

                    @Valid @ModelAttribute
                    CampaignFilterDTO filter) {

        List<ValidityResponseDTO> response =
                offerValidityService.getValidityCampaigns(
                        filter
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Campaign validity details fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET COUPON VALIDITY DETAILS
    // ==================================================

    @GetMapping("/coupons/validity")
    public ResponseEntity<ApiResponseDto<List<ValidityResponseDTO>>>
            getCouponValidity(

                    @Valid @ModelAttribute
                    CampaignFilterDTO filter) {

        filter.setCampaignType(CampaignType.COUPON);

        List<ValidityResponseDTO> response =
                offerValidityService.getValidityCampaigns(
                        filter
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon validity details fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET PROMO CODE VALIDITY DETAILS
    // ==================================================

    @GetMapping("/promo-codes/validity")
    public ResponseEntity<ApiResponseDto<List<ValidityResponseDTO>>>
            getPromoCodeValidity(

                    @Valid @ModelAttribute
                    CampaignFilterDTO filter) {

        filter.setCampaignType(CampaignType.PROMO_CODE);

        List<ValidityResponseDTO> response =
                offerValidityService.getValidityCampaigns(
                        filter
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code validity details fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET VALIDITY DASHBOARD SUMMARY
    // ==================================================

    @GetMapping("/offers/validity/summary")
    public ResponseEntity<ApiResponseDto<ValiditySummaryDTO>>
            getValiditySummary() {

        ValiditySummaryDTO response =
                offerValidityService.getValiditySummary();

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Validity summary fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // UPDATE DISCOUNT OFFER VALIDITY
    // ==================================================

    @PutMapping("/offers/{offerId}/validity")
    public ResponseEntity<ApiResponseDto<Void>>
            updateOfferValidity(

                    @PathVariable("offerId")
                    Long offerId,

                    @Valid @RequestBody
                    ValidityRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateId(offerId);
        validateAdminId(adminId);

        offerValidityService.updateValidity(
                CampaignType.DISCOUNT_OFFER,
                offerId,
                request,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer validity updated successfully",
                        null
                )
        );
    }

    // ==================================================
    // UPDATE COUPON VALIDITY
    // ==================================================

    @PutMapping("/coupons/{couponId}/validity")
    public ResponseEntity<ApiResponseDto<Void>>
            updateCouponValidity(

                    @PathVariable("couponId")
                    Long couponId,

                    @Valid @RequestBody
                    ValidityRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateId(couponId);
        validateAdminId(adminId);

        offerValidityService.updateValidity(
                CampaignType.COUPON,
                couponId,
                request,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Coupon validity updated successfully",
                        null
                )
        );
    }

    // ==================================================
    // UPDATE PROMO CODE VALIDITY
    // ==================================================

    @PutMapping("/promo-codes/{promoCodeId}/validity")
    public ResponseEntity<ApiResponseDto<Void>>
            updatePromoCodeValidity(

                    @PathVariable("promoCodeId")
                    Long promoCodeId,

                    @Valid @RequestBody
                    ValidityRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateId(promoCodeId);
        validateAdminId(adminId);

        offerValidityService.updateValidity(
                CampaignType.PROMO_CODE,
                promoCodeId,
                request,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Promo code validity updated successfully",
                        null
                )
        );
    }

    // ==================================================
    // GET CAMPAIGN STATUS HISTORY
    // ==================================================

    @GetMapping("/offers/validity/{campaignId}/history")
    public ResponseEntity<ApiResponseDto<
            List<CampaignStatusHistoryDTO>>>
            getStatusHistory(

                    @PathVariable("campaignId")
                    Long campaignId) {

        validateId(campaignId);

        List<CampaignStatusHistoryDTO> response =
                offerValidityService.getStatusHistory(
                        campaignId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Campaign status history fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // VALIDATE ID
    // ==================================================

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "ID must be greater than zero"
            );
        }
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
}