package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.SuccessfulPaymentTrend;

@Component
public class SuccessfulPaymentTrendMapper
        implements RowMapper<SuccessfulPaymentTrend> {

    @Override
    public SuccessfulPaymentTrend mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        SuccessfulPaymentTrend dto =
                new SuccessfulPaymentTrend();

        dto.setPeriod(rs.getString("period"));

        dto.setPeriodStart(
                rs.getDate("period_start").toLocalDate()
        );

        dto.setPeriodEnd(
                rs.getDate("period_end").toLocalDate()
        );

        dto.setSuccessfulPayments(
                rs.getLong("successful_payments")
        );

        dto.setTotalAmountReceived(
                rs.getBigDecimal("total_amount_received")
        );

        dto.setPreviousSuccessfulPayments(
                rs.getLong("previous_successful_payments")
        );

        dto.setPreviousTotalAmountReceived(
                rs.getBigDecimal("previous_total_amount_received")
        );

        return dto;
    }
}