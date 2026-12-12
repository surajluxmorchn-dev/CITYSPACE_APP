package app.dao;

import app.entity.PaymentTaxSettings;

public interface PaymentTaxSettingsDao {

    // Fetch tax settings
    PaymentTaxSettings getTaxSettings();

    // Insert tax settings
    int insertTaxSettings(PaymentTaxSettings taxSettings);

    // Update existing tax settings
    int updateTaxSettings(PaymentTaxSettings taxSettings);

}