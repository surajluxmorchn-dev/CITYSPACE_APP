package app.dao;

import app.entity.FeaturedItemSettings;

public interface FeaturedItemSettingsDao {

    FeaturedItemSettings getSettings(String category, String regionId);

    FeaturedItemSettings saveSettings(FeaturedItemSettings settings);

    FeaturedItemSettings updateSettings(FeaturedItemSettings settings);
}