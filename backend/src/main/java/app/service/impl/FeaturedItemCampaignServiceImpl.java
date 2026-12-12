package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.FeaturedItemCampaignDao;
import app.dao.FeaturedItemDao;
import app.dto.FeaturedItemCampaignRequest;
import app.entity.FeaturedItem;
import app.entity.FeaturedItemCampaign;
import app.service.FeaturedItemCampaignService;

@Service
public class FeaturedItemCampaignServiceImpl
        implements FeaturedItemCampaignService {

    private final FeaturedItemCampaignDao campaignDao;
    private final FeaturedItemDao featuredItemDao;

    public FeaturedItemCampaignServiceImpl(
            FeaturedItemCampaignDao campaignDao,
            FeaturedItemDao featuredItemDao) {
        this.campaignDao = campaignDao;
        this.featuredItemDao = featuredItemDao;
    }

    @Override
    @Transactional
    public FeaturedItemCampaign createCampaign(
            Long featuredItemId,
            FeaturedItemCampaignRequest request) {

        FeaturedItem item = featuredItemDao.getFeaturedItemById(featuredItemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Featured item not found"));

        validateCampaign(request);

        FeaturedItemCampaign campaign = new FeaturedItemCampaign();
        campaign.setFeaturedItemId(featuredItemId);
        campaign.setCampaignName(request.getCampaignName());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setBudget(request.getBudget());
        campaign.setBudgetUsed(BigDecimal.ZERO);
        campaign.setStatus("ACTIVE");

        item.setIsSponsored(true);
        featuredItemDao.updateFeaturedItem(item);

        return campaignDao.saveCampaign(campaign);
    }

    @Override
    public FeaturedItemCampaign getCampaign(Long id) {

        FeaturedItemCampaign campaign = campaignDao.getCampaignById(id);

        if (campaign == null) {
            throw new IllegalArgumentException("Campaign not found");
        }

        return campaign;
    }

    @Override
    @Transactional
    public FeaturedItemCampaign updateCampaign(
            Long id,
            FeaturedItemCampaignRequest request) {

        FeaturedItemCampaign campaign = getCampaign(id);

        validateCampaign(request);

        if (request.getBudget().compareTo(campaign.getBudgetUsed()) < 0) {
            throw new IllegalArgumentException(
                    "Budget cannot be lower than the amount already used");
        }

        campaign.setCampaignName(request.getCampaignName());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setBudget(request.getBudget());

        return campaignDao.updateCampaign(campaign);
    }

    private void validateCampaign(FeaturedItemCampaignRequest request) {

        if (request.getStartDate() == null
                || request.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "Campaign start date and end date are required");
        }

        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Campaign start date cannot be in the past");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "Campaign end date must be after start date");
        }

        if (request.getBudget() == null
                || request.getBudget().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Campaign budget must be greater than zero");
        }

        if (request.getCampaignName() == null
                || request.getCampaignName().isBlank()) {
            throw new IllegalArgumentException(
                    "Campaign name is required");
        }
    }
}