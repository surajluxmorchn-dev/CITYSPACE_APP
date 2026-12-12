package app.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PaymentTaxSettingsDao;
import app.entity.PaymentTaxSettings;
import app.mapper.PaymentTaxSettingsRowMapper;

@Repository
public class PaymentTaxSettingsDaoImpl implements PaymentTaxSettingsDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentTaxSettingsRowMapper paymentTaxSettingsRowMapper;

    @Value("${paymentTax.getSettings}")
    private String getSettingsQuery;

    @Value("${paymentTax.insertSettings}")
    private String insertSettingsQuery;

    @Value("${paymentTax.updateSettings}")
    private String updateSettingsQuery;

    // Fetch tax settings
    @Override
    public PaymentTaxSettings getTaxSettings() {

        try {

            return jdbcTemplate.queryForObject(
                    getSettingsQuery,
                    paymentTaxSettingsRowMapper
            );

        } catch (EmptyResultDataAccessException e) {

            return null;
        }
    }

    // Insert tax settings
    @Override
    public int insertTaxSettings(PaymentTaxSettings taxSettings) {

        return jdbcTemplate.update(
                insertSettingsQuery,
                taxSettings.getAutomaticTaxCalculation(),
                taxSettings.getIncludeTaxInPrices()
        );
    }

    // Update tax settings
    @Override
    public int updateTaxSettings(PaymentTaxSettings taxSettings) {

        return jdbcTemplate.update(
                updateSettingsQuery,
                taxSettings.getAutomaticTaxCalculation(),
                taxSettings.getIncludeTaxInPrices(),
                taxSettings.getSettingsId()
        );
    }
}