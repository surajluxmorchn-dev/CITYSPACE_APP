package app.service.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.PaymentTaxSettingsDao;
import app.dto.PaymentTaxSettingsRequest;
import app.dto.PaymentTaxSettingsResponse;
import app.entity.PaymentTaxSettings;
import app.service.PaymentTaxSettingsService;

@Service
public class PaymentTaxSettingsServiceImpl
        implements PaymentTaxSettingsService {

    @Autowired
    private PaymentTaxSettingsDao paymentTaxSettingsDao;

    // Fetch current tax settings
    @Override
    public PaymentTaxSettingsResponse getTaxSettings() {

        PaymentTaxSettings settings =
                paymentTaxSettingsDao.getTaxSettings();

        if (settings == null) {
            return null;
        }

        return mapToResponse(settings);
    }

    // Create initial tax settings
    @Override
    public PaymentTaxSettingsResponse createTaxSettings(
            PaymentTaxSettingsRequest request) {

        validateRequest(request);

        PaymentTaxSettings existingSettings =
                paymentTaxSettingsDao.getTaxSettings();

        if (existingSettings != null) {
            throw new IllegalStateException(
                    "Tax settings already exist. Please update the existing settings.");
        }

        PaymentTaxSettings settings = new PaymentTaxSettings();

        settings.setAutomaticTaxCalculation(
                request.getAutomaticTaxCalculation());

        settings.setIncludeTaxInPrices(
                request.getIncludeTaxInPrices());

        settings.setCreatedAt(LocalDateTime.now());
        settings.setUpdatedAt(LocalDateTime.now());

        paymentTaxSettingsDao.insertTaxSettings(settings);

        return mapToResponse(
                paymentTaxSettingsDao.getTaxSettings());
    }

    // Update existing tax settings
    @Override
    public PaymentTaxSettingsResponse updateTaxSettings(
            PaymentTaxSettingsRequest request) {

        validateRequest(request);

        PaymentTaxSettings existingSettings =
                paymentTaxSettingsDao.getTaxSettings();

        if (existingSettings == null) {
            throw new IllegalStateException(
                    "Tax settings not found. Please create the settings first.");
        }

        existingSettings.setAutomaticTaxCalculation(
                request.getAutomaticTaxCalculation());

        existingSettings.setIncludeTaxInPrices(
                request.getIncludeTaxInPrices());

        existingSettings.setUpdatedAt(LocalDateTime.now());

        paymentTaxSettingsDao.updateTaxSettings(existingSettings);

        return mapToResponse(
                paymentTaxSettingsDao.getTaxSettings());
    }

    // Validate request
    private void validateRequest(
            PaymentTaxSettingsRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Tax settings request cannot be empty.");
        }

        if (request.getAutomaticTaxCalculation() == null) {
            throw new IllegalArgumentException(
                    "Automatic tax calculation setting is required.");
        }

        if (request.getIncludeTaxInPrices() == null) {
            throw new IllegalArgumentException(
                    "Include tax in prices setting is required.");
        }
    }

    // Map entity to response DTO
    private PaymentTaxSettingsResponse mapToResponse(
            PaymentTaxSettings settings) {

        if (settings == null) {
            return null;
        }

        PaymentTaxSettingsResponse response =
                new PaymentTaxSettingsResponse();

        response.setSettingsId(settings.getSettingsId());

        response.setAutomaticTaxCalculation(
                settings.getAutomaticTaxCalculation());

        response.setIncludeTaxInPrices(
                settings.getIncludeTaxInPrices());

        response.setCreatedAt(settings.getCreatedAt());

        response.setUpdatedAt(settings.getUpdatedAt());

        return response;
    }
}