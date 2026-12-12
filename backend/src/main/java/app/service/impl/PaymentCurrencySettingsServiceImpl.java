package app.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.PaymentAcceptedCurrencyDao;
import app.dao.PaymentCurrencySettingsDao;
import app.dto.PaymentCurrencySettingsRequest;
import app.dto.PaymentCurrencySettingsResponse;
import app.entity.PaymentCurrencySettings;
import app.service.PaymentCurrencySettingsService;

@Service
public class PaymentCurrencySettingsServiceImpl implements PaymentCurrencySettingsService {

    @Autowired
    private PaymentCurrencySettingsDao paymentCurrencySettingsDao;

    @Autowired
    private PaymentAcceptedCurrencyDao paymentAcceptedCurrencyDao;

    @Override
    public PaymentCurrencySettingsResponse getCurrencySettings() {

        PaymentCurrencySettings settings =
                paymentCurrencySettingsDao.getCurrencySettings();

        if (settings == null) {
            throw new IllegalStateException("Currency settings not found");
        }

        return mapToResponse(settings);
    }

    @Override
    public PaymentCurrencySettingsResponse createCurrencySettings(
            PaymentCurrencySettingsRequest request) {

        validateRequest(request);

        PaymentCurrencySettings existingSettings =
                paymentCurrencySettingsDao.getCurrencySettings();

        if (existingSettings != null) {
            throw new IllegalStateException(
                    "Currency settings already exist. Please update the existing settings.");
        }

        PaymentCurrencySettings settings = new PaymentCurrencySettings();

        settings.setPrimaryCurrency(request.getPrimaryCurrency());
        settings.setAutoConvertCheckoutPrices(
                request.getAutoConvertCheckoutPrices());

        LocalDateTime now = LocalDateTime.now();

        settings.setCreatedAt(now);
        settings.setUpdatedAt(now);

        int result = paymentCurrencySettingsDao.insertCurrencySettings(settings);

        if (result <= 0) {
            throw new IllegalStateException("Failed to create currency settings");
        }

        PaymentCurrencySettings savedSettings =
                paymentCurrencySettingsDao.getCurrencySettings();

        return mapToResponse(savedSettings);
    }

    @Override
    public PaymentCurrencySettingsResponse updateCurrencySettings(
            Long settingsId,
            PaymentCurrencySettingsRequest request) {

        if (settingsId == null || settingsId <= 0) {
            throw new IllegalArgumentException("Invalid currency settings ID");
        }

        validateRequest(request);

        PaymentCurrencySettings existingSettings =
                paymentCurrencySettingsDao.getCurrencySettings();

        if (existingSettings == null) {
            throw new IllegalStateException("Currency settings not found");
        }

        if (!existingSettings.getSettingsId().equals(settingsId)) {
            throw new IllegalArgumentException(
                    "Currency settings ID does not match the existing configuration");
        }

        boolean primaryCurrencyChanged =
                !existingSettings.getPrimaryCurrency()
                        .equals(request.getPrimaryCurrency());

        if (primaryCurrencyChanged) {

            List<?> acceptedCurrencies =
                    paymentAcceptedCurrencyDao.getAllAcceptedCurrencies();

            if (!acceptedCurrencies.isEmpty()) {
                throw new IllegalStateException(
                        "Primary currency cannot be changed while accepted currencies exist. "
                        + "Update or remove the accepted currencies first.");
            }
        }

        existingSettings.setPrimaryCurrency(request.getPrimaryCurrency());

        existingSettings.setAutoConvertCheckoutPrices(
                request.getAutoConvertCheckoutPrices());

        existingSettings.setUpdatedAt(LocalDateTime.now());

        int result =
                paymentCurrencySettingsDao.updateCurrencySettings(existingSettings);

        if (result <= 0) {
            throw new IllegalStateException("Failed to update currency settings");
        }

        PaymentCurrencySettings updatedSettings =
                paymentCurrencySettingsDao.getCurrencySettings();

        return mapToResponse(updatedSettings);
    }

    private void validateRequest(PaymentCurrencySettingsRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Currency settings request cannot be null");
        }

        if (request.getPrimaryCurrency() == null
                || request.getPrimaryCurrency().isBlank()) {

            throw new IllegalArgumentException("Primary currency is required");
        }

        if (!request.getPrimaryCurrency().matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException(
                    "Primary currency must contain exactly three uppercase letters");
        }

        if (request.getAutoConvertCheckoutPrices() == null) {
            throw new IllegalArgumentException(
                    "Auto convert checkout prices setting is required");
        }
    }

    private PaymentCurrencySettingsResponse mapToResponse(
            PaymentCurrencySettings settings) {

        PaymentCurrencySettingsResponse response =
                new PaymentCurrencySettingsResponse();

        response.setSettingsId(settings.getSettingsId());
        response.setPrimaryCurrency(settings.getPrimaryCurrency());

        response.setAutoConvertCheckoutPrices(
                settings.getAutoConvertCheckoutPrices());

        response.setCreatedAt(settings.getCreatedAt());
        response.setUpdatedAt(settings.getUpdatedAt());

        return response;
    }
}