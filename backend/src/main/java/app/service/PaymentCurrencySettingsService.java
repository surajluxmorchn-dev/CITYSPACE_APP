package app.service;

import app.dto.PaymentCurrencySettingsRequest;
import app.dto.PaymentCurrencySettingsResponse;

public interface PaymentCurrencySettingsService {

    PaymentCurrencySettingsResponse getCurrencySettings();

    PaymentCurrencySettingsResponse createCurrencySettings(
            PaymentCurrencySettingsRequest request);

    PaymentCurrencySettingsResponse updateCurrencySettings(
            Long settingsId,
            PaymentCurrencySettingsRequest request);
}