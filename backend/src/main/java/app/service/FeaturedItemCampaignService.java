package app.service;

import app.dto.FeaturedItemCampaignRequest;
import app.entity.FeaturedItemCampaign;

public interface FeaturedItemCampaignService {

    FeaturedItemCampaign createCampaign(
            Long featuredItemId,
            FeaturedItemCampaignRequest request);

    FeaturedItemCampaign getCampaign(Long id);

    FeaturedItemCampaign updateCampaign(
            Long id,
            FeaturedItemCampaignRequest request);
}