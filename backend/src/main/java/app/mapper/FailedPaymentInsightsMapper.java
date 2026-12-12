package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.FailedPaymentInsights;

@Component
public class FailedPaymentInsightsMapper
        implements RowMapper<FailedPaymentInsights> {

    @Override
    public FailedPaymentInsights mapRow(
            ResultSet rs,
            int rowNum) throws SQLException {

        FailedPaymentInsights dto =
                new FailedPaymentInsights();

        dto.setMostFrequentErrorCode(
                rs.getString("most_frequent_error_code"));

        dto.setMostFrequentErrorDescription(
                rs.getString("most_frequent_error_description"));

        dto.setMostFrequentErrorCount(
                rs.getLong("most_frequent_error_count"));

        dto.setMostFrequentErrorPercentage(
                rs.getBigDecimal("most_frequent_error_percentage"));

        dto.setRecoverableFailureCount(
                rs.getLong("recoverable_failure_count"));

        dto.setNonRecoverableFailureCount(
                rs.getLong("non_recoverable_failure_count"));

        dto.setRecoverableFailurePercentage(
                rs.getBigDecimal("recoverable_failure_percentage"));

        dto.setNonRecoverableFailurePercentage(
                rs.getBigDecimal("non_recoverable_failure_percentage"));

        dto.setRetryOpportunities(
                rs.getLong("retry_opportunities"));

        return dto;
    }
}