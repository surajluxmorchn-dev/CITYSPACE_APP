package app.service;

import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusRequestDTO;
import app.dto.DiscountOfferRequestDTO;
import app.dto.DiscountOfferResponseDTO;
import app.dto.DiscountOfferSummaryDTO;
import app.dto.PaginationResponseDTO;

public interface DiscountOfferService {

    DiscountOfferResponseDTO createDiscountOffer(DiscountOfferRequestDTO request, String adminId);

    DiscountOfferResponseDTO updateDiscountOffer(Long id, DiscountOfferRequestDTO request, String adminId);

    DiscountOfferResponseDTO getDiscountOffer(Long id);

    PaginationResponseDTO<DiscountOfferResponseDTO> getDiscountOffers(CampaignFilterDTO filter);

    DiscountOfferSummaryDTO getDiscountOfferSummary();

    void updateDiscountOfferStatus(Long id, CampaignStatusRequestDTO request, String adminId);

    void archiveDiscountOffer(Long id, String adminId);
}
