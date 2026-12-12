package app.service;

import app.dto.FeaturedItemSettingsRequest;
import app.entity.FeaturedItemSettings;

public interface FeaturedItemSettingsService {

    FeaturedItemSettings saveOrUpdateSettings(
            FeaturedItemSettingsRequest request);
}