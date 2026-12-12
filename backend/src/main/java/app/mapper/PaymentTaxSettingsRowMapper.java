package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PaymentTaxSettings;

@Component
public class PaymentTaxSettingsRowMapper
        implements RowMapper<PaymentTaxSettings> {

    @Override
    public PaymentTaxSettings mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PaymentTaxSettings settings = new PaymentTaxSettings();

        settings.setSettingsId(rs.getLong("settings_id"));

        settings.setAutomaticTaxCalculation(
                rs.getBoolean("automatic_tax_calculation"));

        settings.setIncludeTaxInPrices(
                rs.getBoolean("include_tax_in_prices"));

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