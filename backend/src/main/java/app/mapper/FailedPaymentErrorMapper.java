package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.FailedPaymentError;

@Component
public class FailedPaymentErrorMapper
        implements RowMapper<FailedPaymentError> {

    @Override
    public FailedPaymentError mapRow(
            ResultSet rs,
            int rowNum) throws SQLException {

        FailedPaymentError dto = new FailedPaymentError();

        dto.setErrorCode(rs.getString("error_code"));
        dto.setErrorDescription(rs.getString("error_description"));
        dto.setOccurrenceCount(rs.getLong("occurrence_count"));
        dto.setPercentage(rs.getBigDecimal("percentage"));

        return dto;
    }
}