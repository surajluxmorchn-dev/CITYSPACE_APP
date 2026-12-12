package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PaymentCurrencySettings;

@Component
public class PaymentCurrencySettingsRowMapper
        implements RowMapper<PaymentCurrencySettings> {

    @Override
    public PaymentCurrencySettings mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PaymentCurrencySettings settings =
                new PaymentCurrencySettings();

        settings.setSettingsId(
                rs.getLong("settings_id"));

        settings.setPrimaryCurrency(
                rs.getString("primary_currency"));

        settings.setAutoConvertCheckoutPrices(
                rs.getBoolean("auto_convert_checkout_prices"));

        settings.setCreatedAt(
                rs.getTimestamp("created_at") != null
                        ? rs.getTimestamp("created_at").toLocalDateTime()
                        : null);

        settings.setUpdatedAt(
                rs.getTimestamp("updated_at") != null
                        ? rs.getTimestamp("updated_at").toLocalDateTime()
                        : null);

        return settings;
    }
}