package app.dao;

import app.entity.PaymentCurrencySettings;

public interface PaymentCurrencySettingsDao {

    // Fetch current currency settings
    PaymentCurrencySettings getCurrencySettings();

    // Insert initial currency settings
    int insertCurrencySettings(PaymentCurrencySettings currencySettings);

    // Update existing currency settings
    int updateCurrencySettings(PaymentCurrencySettings currencySettings);

}