package app.controller.AdminControllers;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.ApiResponseDto;
import app.dto.DiscountOfferRequestDTO;
import app.dto.DiscountOfferResponseDTO;
import app.dto.DiscountOfferSummaryDTO;
import app.dto.PaginationResponseDTO;
import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusRequestDTO;

import app.service.DiscountOfferService;
import app.exception.GlobalExceptionHandler.BadRequestException;

@RestController
@Profile("local")
@RequestMapping("/api/admin/offers")
public class DiscountOfferController {

    private final DiscountOfferService discountOfferService;

    public DiscountOfferController(
            DiscountOfferService discountOfferService) {

        this.discountOfferService = discountOfferService;
    }

    // ==================================================
    // CREATE DISCOUNT OFFER
    // ==================================================

    @PostMapping
    public ResponseEntity<ApiResponseDto<DiscountOfferResponseDTO>>
            createDiscountOffer(

                    @Valid @RequestBody
                    DiscountOfferRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateAdminId(adminId);

        DiscountOfferResponseDTO response =
                discountOfferService.createDiscountOffer(
                        request,
                        adminId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponseDto.success(
                                201,
                                "Discount offer created successfully",
                                response
                        )
                );
    }

    // ==================================================
    // GET ALL DISCOUNT OFFERS WITH FILTER
    // ==================================================

    @GetMapping
    public ResponseEntity<ApiResponseDto<
            PaginationResponseDTO<DiscountOfferResponseDTO>>>
            getDiscountOffers(

                    @Valid @ModelAttribute
                    CampaignFilterDTO filter) {

        PaginationResponseDTO<DiscountOfferResponseDTO> response =
                discountOfferService.getDiscountOffers(filter);

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offers fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // GET DISCOUNT OFFER BY ID
    // ==================================================

    @GetMapping("/{offerId}")
    public ResponseEntity<ApiResponseDto<DiscountOfferResponseDTO>>
            getDiscountOffer(

                    @PathVariable("offerId")
                    Long offerId) {

        validateOfferId(offerId);

        DiscountOfferResponseDTO response =
                discountOfferService.getDiscountOffer(
                        offerId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // UPDATE DISCOUNT OFFER
    // ==================================================

    @PutMapping("/{offerId}")
    public ResponseEntity<ApiResponseDto<DiscountOfferResponseDTO>>
            updateDiscountOffer(

                    @PathVariable("offerId")
                    Long offerId,

                    @Valid @RequestBody
                    DiscountOfferRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateOfferId(offerId);
        validateAdminId(adminId);

        DiscountOfferResponseDTO response =
                discountOfferService.updateDiscountOffer(
                        offerId,
                        request,
                        adminId
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer updated successfully",
                        response
                )
        );
    }

    // ==================================================
    // UPDATE DISCOUNT OFFER STATUS
    // ==================================================

    @PatchMapping("/{offerId}/status")
    public ResponseEntity<ApiResponseDto<Void>>
            updateDiscountOfferStatus(

                    @PathVariable("offerId")
                    Long offerId,

                    @Valid @RequestBody
                    CampaignStatusRequestDTO request,

                    @RequestHeader("adminId")
                    String adminId) {

        validateOfferId(offerId);
        validateAdminId(adminId);

        discountOfferService.updateDiscountOfferStatus(
                offerId,
                request,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer status updated successfully",
                        null
                )
        );
    }

    // ==================================================
    // DELETE / ARCHIVE DISCOUNT OFFER
    // ==================================================

    @DeleteMapping("/{offerId}")
    public ResponseEntity<ApiResponseDto<Void>>
            archiveDiscountOffer(

                    @PathVariable("offerId")
                    Long offerId,

                    @RequestHeader("adminId")
                    String adminId) {

        validateOfferId(offerId);
        validateAdminId(adminId);

        discountOfferService.archiveDiscountOffer(
                offerId,
                adminId
        );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer archived successfully",
                        null
                )
        );
    }

    // ==================================================
    // DISCOUNT OFFER DASHBOARD SUMMARY
    // ==================================================

    @GetMapping("/summary")
    public ResponseEntity<ApiResponseDto<DiscountOfferSummaryDTO>>
            getDiscountOfferSummary() {

        DiscountOfferSummaryDTO response =
                discountOfferService.getDiscountOfferSummary();

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Discount offer summary fetched successfully",
                        response
                )
        );
    }

    // ==================================================
    // ADMIN ID VALIDATION
    // ==================================================

    private void validateAdminId(String adminId) {

        if (adminId == null || adminId.isBlank()) {

            throw new BadRequestException(
                    "Admin ID is required"
            );
        }
    }

    // ==================================================
    // OFFER ID VALIDATION
    // ==================================================

    private void validateOfferId(Long offerId) {

        if (offerId == null || offerId <= 0) {

            throw new BadRequestException(
                    "Offer ID must be greater than zero"
            );
        }
    }
}