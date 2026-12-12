package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PaymentAcceptedCurrency;

@Component
public class PaymentAcceptedCurrencyRowMapper
        implements RowMapper<PaymentAcceptedCurrency> {

    @Override
    public PaymentAcceptedCurrency mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PaymentAcceptedCurrency currency =
                new PaymentAcceptedCurrency();

        currency.setCurrencyId(
                rs.getLong("currency_id"));

        currency.setCurrencyCode(
                rs.getString("currency_code"));

        currency.setCurrencyName(
                rs.getString("currency_name"));

        currency.setCurrencySymbol(
                rs.getString("currency_symbol"));

        currency.setExchangeRate(
                rs.getBigDecimal("exchange_rate"));

        currency.setStatus(
                rs.getBoolean("status"));

        currency.setCreatedAt(
                rs.getTimestamp("created_at") != null
                        ? rs.getTimestamp("created_at").toLocalDateTime()
                        : null);

        currency.setUpdatedAt(
                rs.getTimestamp("updated_at") != null
                        ? rs.getTimestamp("updated_at").toLocalDateTime()
                        : null);

        return currency;
    }
}