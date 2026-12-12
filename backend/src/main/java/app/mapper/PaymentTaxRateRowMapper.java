package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PaymentTaxRate;

@Component
public class PaymentTaxRateRowMapper
        implements RowMapper<PaymentTaxRate> {

    @Override
    public PaymentTaxRate mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PaymentTaxRate taxRate = new PaymentTaxRate();

        taxRate.setTaxRateId(rs.getLong("tax_rate_id"));

        taxRate.setTaxName(
                rs.getString("tax_name"));

        taxRate.setRegion(
                rs.getString("region"));

        taxRate.setTaxRate(
                rs.getBigDecimal("tax_rate"));

        taxRate.setTaxType(
                rs.getString("tax_type"));

        taxRate.setStatus(
                rs.getBoolean("status"));

        taxRate.setCreatedAt(
                rs.getTimestamp("created_at") != null
                        ? rs.getTimestamp("created_at").toLocalDateTime()
                        : null);

        taxRate.setUpdatedAt(
                rs.getTimestamp("updated_at") != null
                        ? rs.getTimestamp("updated_at").toLocalDateTime()
                        : null);

        return taxRate;
    }
}