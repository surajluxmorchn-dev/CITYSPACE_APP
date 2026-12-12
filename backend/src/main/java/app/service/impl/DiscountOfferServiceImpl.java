package app.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import app.dao.OffersDao;
import app.dto.CampaignFilterDTO;
import app.dto.CampaignStatusRequestDTO;
import app.dto.DiscountOfferRequestDTO;
import app.dto.DiscountOfferResponseDTO;
import app.dto.DiscountOfferSummaryDTO;
import app.dto.PaginationResponseDTO;
import app.entity.CampaignCode;
import app.entity.CampaignUsageLimit;
import app.entity.DiscountOffer;
import app.exception.GlobalExceptionHandler.BadRequestException;
import app.exception.GlobalExceptionHandler.InvalidStatusException;
import app.exception.GlobalExceptionHandler.ResourceNotFoundException;
import app.service.DiscountOfferService;
import app.service.OffersService.BookingGateway;
import app.util.CampaignStatus;
import app.util.CampaignType;
import jakarta.validation.Validator;

@Service
@Validated
@Transactional(isolation = Isolation.READ_COMMITTED)
public class DiscountOfferServiceImpl extends CampaignServiceSupport implements DiscountOfferService {

    public DiscountOfferServiceImpl(OffersDao offersDao, Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider) {
        super(offersDao, validator, gatewayProvider);
    }

    // Validate admin and request, save the offer, then register its shared campaign settings.
    @Override
    public DiscountOfferResponseDTO createDiscountOffer(DiscountOfferRequestDTO request, String adminId) {
        validateAdmin(adminId);
        validateRequest(request);
        LocalDateTime currentTime = currentDateTime();
        String code = normalizeCode(request.getOfferCode());
        checkDuplicateCode(code);
        DiscountOffer discountOffer = new DiscountOffer();
        discountOffer.setOfferName(request.getOfferName());
        discountOffer.setDescription(request.getDescription());
        discountOffer.setDiscountType(request.getDiscountType());
        discountOffer.setDiscountValue(request.getDiscountValue());
        discountOffer.setValidFrom(request.getValidFrom());
        discountOffer.setValidUntil(request.getValidUntil());
        discountOffer.setApplicability(request.getApplicability());
        discountOffer.setEnabled(request.getEnabled());
        discountOffer.setOfferCode(code);
        discountOffer.setOfferStatus(calculateStatus(request.getEnabled(), request.getValidFrom(), request.getValidUntil(), currentTime));
        discountOffer.setCreatedBy(adminId);
        discountOffer.setUpdatedBy(adminId);
        discountOffer.setCreatedAt(currentTime);
        discountOffer.setUpdatedAt(currentTime);
        Long id = offersDao.createDiscountOffer(discountOffer);
        registerCampaign(CampaignType.DISCOUNT_OFFER, id, code, request.getGlobalLimit(), request.getPerUserLimit(),
                request.getMinimumOrderValue(), request.getMaximumDiscount(), request.getApplicableEvents(), adminId,
                currentTime);
        return toDiscountOffer(requireRecord(offersDao.findDiscountOfferById(id)));
    }

    @Override
    public DiscountOfferResponseDTO updateDiscountOffer(Long id, DiscountOfferRequestDTO request, String adminId) {
        validateAdmin(adminId);
        validateRequest(request);
        CampaignCode campaign = lockCampaignRegistry(CampaignType.DISCOUNT_OFFER, id);
        DiscountOffer discountOffer = requireRecord(offersDao.lockDiscountOffer(id));
        if (discountOffer.getArchivedAt() != null) {
            throw new InvalidStatusException("Campaign is archived");
        }
        if (!discountOffer.getOfferCode().equals(normalizeCode(request.getOfferCode()))) {
            throw new BadRequestException("Campaign code is immutable");
        }
        if (!Objects.equals(discountOffer.getEnabled(), request.getEnabled())) {
            throw new BadRequestException("Use the status endpoint to change enabled status");
        }
        LocalDateTime currentTime = currentDateTime();
        CampaignStatus previousStatus = discountOffer.getOfferStatus();
        discountOffer.setOfferName(request.getOfferName());
        discountOffer.setDescription(request.getDescription());
        discountOffer.setDiscountType(request.getDiscountType());
        discountOffer.setDiscountValue(request.getDiscountValue());
        discountOffer.setValidFrom(request.getValidFrom());
        discountOffer.setValidUntil(request.getValidUntil());
        discountOffer.setApplicability(request.getApplicability());
        discountOffer.setUpdatedBy(adminId);
        discountOffer.setUpdatedAt(currentTime);
        verifyUpdatedRows(offersDao.updateDiscountOffer(discountOffer));
        saveUsageLimits(getUsageLimits(campaign.getCampaignId()), request.getGlobalLimit(), request.getPerUserLimit(),
                request.getMinimumOrderValue(), request.getMaximumDiscount(), adminId, currentTime);
        replaceApplicableEvents(campaign.getCampaignId(), request.getApplicableEvents(), currentTime);
        CampaignStatus newStatus = calculateAutomaticStatus(previousStatus, discountOffer.getEnabled(), discountOffer.getValidFrom(), discountOffer.getValidUntil(), currentTime);
        saveCampaignStatus(campaign, previousStatus, newStatus, discountOffer.getEnabled(), "Campaign updated", adminId, currentTime);
        return toDiscountOffer(requireRecord(offersDao.findDiscountOfferById(id)));
    }

    @Override
    public DiscountOfferResponseDTO getDiscountOffer(Long id) {
        DiscountOffer discountOffer = requireRecord(offersDao.findDiscountOfferById(id));
        if (discountOffer.getArchivedAt() != null) {
            throw new ResourceNotFoundException("Campaign not found");
        }
        return toDiscountOffer(discountOffer);
    }

    @Override
    public PaginationResponseDTO<DiscountOfferResponseDTO> getDiscountOffers(CampaignFilterDTO filter) {
        validateFilter(filter);
        String type = name(filter.getDiscountType()), state = name(filter.getStatus());
        List<DiscountOffer> rows = offersDao.searchDiscountOffers(filter.getSearch(), type, state, filter.getFromDate(), filter.getToDate(), filter.getEventId(),
                filter.getSortBy(), "DESC".equalsIgnoreCase(filter.getSortDirection()), filter.getPage(), filter.getSize());
        long total = offersDao.countDiscountOffers(filter.getSearch(), type, state, filter.getFromDate(), filter.getToDate(),
                filter.getEventId());
        List<DiscountOfferResponseDTO> responses = new ArrayList<>();

        for (DiscountOffer discountOffer : rows) {
            responses.add(toDiscountOffer(discountOffer));
        }

        return buildPage(Collections.unmodifiableList(responses), filter, total);
    }

    private DiscountOfferResponseDTO toDiscountOffer(DiscountOffer discountOffer) {
        DiscountOfferResponseDTO response = new DiscountOfferResponseDTO();
        BeanUtils.copyProperties(discountOffer, response);
        Long id = findCampaignRegistry(CampaignType.DISCOUNT_OFFER, discountOffer.getOfferId()).getCampaignId();
        CampaignUsageLimit usageLimit = getUsageLimits(id);
        long successfulUsage = offersDao.countSuccessfulRedemptions(id);
        long occupiedUsage = offersDao.countOccupiedRedemptions(id, currentDateTime());
        response.setCampaignId(id);
        response.setApplicableEvents(getApplicableEvents(id));
        response.setGlobalLimit(usageLimit.getGlobalLimit());
        response.setPerUserLimit(usageLimit.getPerUserLimit());
        response.setMinimumOrderValue(usageLimit.getMinimumOrderValue());
        response.setMaximumDiscount(usageLimit.getMaximumDiscount());
        response.setTotalRedemptions(successfulUsage);
        response.setReservedUsage(Math.max(0, occupiedUsage - successfulUsage));
        response.setRemainingUsage(calculateRemainingUsage(usageLimit.getGlobalLimit(), occupiedUsage));
        response.setUnlimitedUsage(usageLimit.getGlobalLimit() == null);
        response.setExpired(!discountOffer.getValidUntil().isAfter(currentDateTime()));
        return response;
    }

    @Override
    public void updateDiscountOfferStatus(Long id, CampaignStatusRequestDTO request, String adminId) {
        validateAdmin(adminId);
        validateRequest(request);
        updateManualStatus(lockCampaignRegistry(CampaignType.DISCOUNT_OFFER, id), request, adminId);
    }

    @Override
    public void archiveDiscountOffer(Long id, String adminId) {
        validateAdmin(adminId);
        CampaignCode campaign = lockCampaignRegistry(CampaignType.DISCOUNT_OFFER, id);
        Snapshot campaignDetails = getCampaignSnapshot(campaign);
        LocalDateTime currentTime = currentDateTime();
        if (offersDao.countOccupiedRedemptions(campaign.getCampaignId(), currentTime) > offersDao.countSuccessfulRedemptions(campaign.getCampaignId())) {
            throw new InvalidStatusException("Campaign has pending reservations");
        }
        verifyUpdatedRows(offersDao.archiveDiscountOffer(id, adminId, currentTime));
        saveStatusHistory(campaign.getCampaignId(), campaignDetails.status(), CampaignStatus.ARCHIVED, "Archived", adminId, currentTime);
    }

    @Override
    public DiscountOfferSummaryDTO getDiscountOfferSummary() {
        Map<String, Object> metrics = offersDao.getDiscountOfferSummary(currentDateTime());
        DiscountOfferSummaryDTO response = new DiscountOfferSummaryDTO();
        response.setTotalOffers(readLong(metrics, "total"));
        response.setActiveOffers(readLong(metrics, "active"));
        response.setInactiveOffers(readLong(metrics, "inactive"));
        response.setExpiredOffers(readLong(metrics, "expired"));
        response.setPercentageDiscounts(readLong(metrics, "percentage_count"));
        response.setFlatRateDiscounts(readLong(metrics, "flat_count"));
        response.setTotalRedemptions(readLong(metrics, "total_usage"));
        return response;
    }
}
