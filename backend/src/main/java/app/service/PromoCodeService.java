package app.service;

import java.util.List;

import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusRequestDTO;
import app.dto.PaginationResponseDTO;
import app.dto.PromoCodeRequestDTO;
import app.dto.PromoCodeResponseDTO;
import app.dto.PromoCodeSummaryDTO;
import app.dto.ReferralTrackingDTO;

public interface PromoCodeService {

    // ADMIN - CREATE PROMO CODE

    PromoCodeResponseDTO createPromoCode(
            PromoCodeRequestDTO request,
            String adminId
    );

    // ADMIN - UPDATE PROMO CODE

    PromoCodeResponseDTO updatePromoCode(
            Long id,
            PromoCodeRequestDTO request,
            String adminId
    );

    // ADMIN - GET PROMO CODE

    PromoCodeResponseDTO getPromoCode(Long id);

    // ADMIN - GET ALL PROMO CODES

    PaginationResponseDTO<PromoCodeResponseDTO> getPromoCodes(
            CampaignFilterDTO filter
    );

    // ADMIN - GET SUMMARY

    PromoCodeSummaryDTO getPromoCodeSummary();

    // ADMIN - UPDATE STATUS

    void updatePromoCodeStatus(
            Long id,
            CampaignStatusRequestDTO request,
            String adminId
    );

    // ADMIN - ARCHIVE PROMO CODE

    void archivePromoCode(
            Long id,
            String adminId
    );

    // ADMIN - REFERRAL TRACKING

    List<ReferralTrackingDTO> getReferrals(Long promoId);

    // CUSTOMER - VALIDATE PROMO CODE

    PromoCodeResponseDTO validatePromoCode(
            PromoCodeRequestDTO requestDto
    );

    // CUSTOMER - APPLY PROMO CODE

    PromoCodeResponseDTO applyPromoCode(
            String bookingId,
            PromoCodeRequestDTO requestDto
    );
}