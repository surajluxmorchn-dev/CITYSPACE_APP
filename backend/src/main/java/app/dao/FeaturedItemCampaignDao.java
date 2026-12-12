package app.dao;

import java.util.List;

import app.entity.FeaturedItemCampaign;

public interface FeaturedItemCampaignDao {

    FeaturedItemCampaign saveCampaign(FeaturedItemCampaign campaign);

    FeaturedItemCampaign getCampaignById(Long id);

    List<FeaturedItemCampaign> getCampaignsByFeaturedItemId(Long featuredItemId);

    FeaturedItemCampaign updateCampaign(FeaturedItemCampaign campaign);

    void deleteCampaign(Long id);
}