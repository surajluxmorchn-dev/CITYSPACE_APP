package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.FailedPaymentSummary;

@Component
public class FailedPaymentSummaryMapper
        implements RowMapper<FailedPaymentSummary> {

    @Override
    public FailedPaymentSummary mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        FailedPaymentSummary dto =
                new FailedPaymentSummary();

        // Current 30-day summary
        dto.setTotalFailedAttempts(
                rs.getLong("total_failed_attempts"));

        dto.setFailedPaymentRate(
                rs.getBigDecimal("failed_payment_rate"));

        dto.setRevenueAtRisk(
                rs.getBigDecimal("revenue_at_risk"));

        dto.setRecoveryByRetryPercentage(
                rs.getBigDecimal("recovery_by_retry_percentage"));

        // Previous 30-day summary
        dto.setPreviousFailedAttempts(
                rs.getLong("previous_failed_attempts"));

        dto.setPreviousFailedPaymentRate(
                rs.getBigDecimal("previous_failed_payment_rate"));

        dto.setPreviousRevenueAtRisk(
                rs.getBigDecimal("previous_revenue_at_risk"));

        dto.setPreviousRecoveryPercentage(
                rs.getBigDecimal("previous_recovery_percentage"));

        return dto;
    }
}