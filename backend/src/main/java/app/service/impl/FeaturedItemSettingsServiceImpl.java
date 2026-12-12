package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.FeaturedItemSettingsDao;
import app.dto.FeaturedItemSettingsRequest;
import app.entity.FeaturedItemSettings;
import app.service.FeaturedItemSettingsService;

@Service
public class FeaturedItemSettingsServiceImpl
        implements FeaturedItemSettingsService {

    private final FeaturedItemSettingsDao settingsDao;

    public FeaturedItemSettingsServiceImpl(
            FeaturedItemSettingsDao settingsDao) {
        this.settingsDao = settingsDao;
    }

    @Override
    @Transactional
    public FeaturedItemSettings saveOrUpdateSettings(
            FeaturedItemSettingsRequest request) {

        if (request.getCategory() == null
                || request.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }

        if (request.getRegionId() == null
                || request.getRegionId().isBlank()) {
            throw new IllegalArgumentException("Region ID is required");
        }

        if (request.getDisplayCount() == null
                || request.getDisplayCount() < 1
                || request.getDisplayCount() > 6) {
            throw new IllegalArgumentException(
                    "Display count must be between 1 and 6");
        }

        if (request.getFillEmptySlots() == null) {
            throw new IllegalArgumentException(
                    "Fill Empty Slots value is required");
        }

        FeaturedItemSettings existing = settingsDao.getSettings(
                request.getCategory().toUpperCase(),
                request.getRegionId());

        FeaturedItemSettings settings = new FeaturedItemSettings();

        settings.setCategory(request.getCategory().toUpperCase());
        settings.setRegionId(request.getRegionId());
        settings.setDisplayCount(request.getDisplayCount());
        settings.setFillEmptySlots(request.getFillEmptySlots());

        if (existing == null) {
            return settingsDao.saveSettings(settings);
        }

        settings.setId(existing.getId());

        return settingsDao.updateSettings(settings);
    }
}
