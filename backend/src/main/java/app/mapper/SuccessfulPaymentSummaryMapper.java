package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.SuccessfulPaymentSummary;

@Component
public class SuccessfulPaymentSummaryMapper implements RowMapper<SuccessfulPaymentSummary> {

    @Override
    public SuccessfulPaymentSummary mapRow(ResultSet rs, int rowNum) throws SQLException {

        SuccessfulPaymentSummary dto = new SuccessfulPaymentSummary();

        // Current period metrics
        dto.setTotalSuccessfulPayments(rs.getLong("total_successful_payments"));
        dto.setTotalAmountReceived(rs.getBigDecimal("total_amount_received"));
        dto.setAveragePaymentAmount(rs.getBigDecimal("average_payment_amount"));
        dto.setSuccessRate(rs.getBigDecimal("success_rate"));

        // Previous period metrics
        dto.setPreviousSuccessfulPayments(rs.getLong("previous_successful_payments"));
        dto.setPreviousTotalAmount(rs.getBigDecimal("previous_total_amount"));
        dto.setPreviousAveragePaymentAmount(rs.getBigDecimal("previous_average_payment_amount"));
        dto.setPreviousSuccessRate(rs.getBigDecimal("previous_success_rate"));

        return dto;
    }
}