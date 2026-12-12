package app.service;

import app.dto.PaymentTaxSettingsRequest;
import app.dto.PaymentTaxSettingsResponse;

public interface PaymentTaxSettingsService {

    // Fetch current tax settings
    PaymentTaxSettingsResponse getTaxSettings();

    // Create initial tax settings
    PaymentTaxSettingsResponse createTaxSettings(
            PaymentTaxSettingsRequest request);

    // Update existing tax settings
    PaymentTaxSettingsResponse updateTaxSettings(
            PaymentTaxSettingsRequest request);
}