package app.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PaymentCurrencySettingsDao;
import app.entity.PaymentCurrencySettings;
import app.mapper.PaymentCurrencySettingsRowMapper;

@Repository
public class PaymentCurrencySettingsDaoImpl implements PaymentCurrencySettingsDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentCurrencySettingsRowMapper paymentCurrencySettingsRowMapper;

    @Value("${paymentCurrency.getSettings}")
    private String getCurrencySettingsQuery;

    @Value("${paymentCurrency.insertSettings}")
    private String insertCurrencySettingsQuery;

    @Value("${paymentCurrency.updateSettings}")
    private String updateCurrencySettingsQuery;

    @Override
    public PaymentCurrencySettings getCurrencySettings() {

        try {
            return jdbcTemplate.queryForObject(
                    getCurrencySettingsQuery,
                    paymentCurrencySettingsRowMapper
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int insertCurrencySettings(PaymentCurrencySettings currencySettings) {

        return jdbcTemplate.update(
                insertCurrencySettingsQuery,
                currencySettings.getPrimaryCurrency(),
                currencySettings.getAutoConvertCheckoutPrices()
        );
    }

    @Override
    public int updateCurrencySettings(PaymentCurrencySettings currencySettings) {

        return jdbcTemplate.update(
                updateCurrencySettingsQuery,
                currencySettings.getPrimaryCurrency(),
                currencySettings.getAutoConvertCheckoutPrices(),
                currencySettings.getSettingsId()
        );
    }
}