package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.FailedPayment;

@Component
public class FailedPaymentMapper implements RowMapper<FailedPayment> {

    @Override
    public FailedPayment mapRow(ResultSet rs, int rowNum) throws SQLException {

        FailedPayment dto = new FailedPayment();

        dto.setPaymentId(rs.getString("payment_id"));
        dto.setTransactionId(rs.getString("transaction_id"));
        dto.setOrderId(rs.getString("booking_id"));

        dto.setPaymentDate(
                rs.getTimestamp("payment_date") != null
                        ? rs.getTimestamp("payment_date").toLocalDateTime()
                        : null
        );

        dto.setPaymentType(rs.getString("payment_type"));
        dto.setAmount(rs.getBigDecimal("amount"));
        dto.setPaymentStatus(rs.getString("payment_status"));

        dto.setErrorCode(rs.getString("error_code"));
        dto.setErrorDescription(rs.getString("error_description"));

        dto.setRecoverable(
                rs.getObject("is_recoverable") != null
                        ? rs.getBoolean("is_recoverable")
                        : null
        );

        dto.setRecommendedNextStep(rs.getString("recommended_next_step"));
        dto.setCustomerName(rs.getString("customer_name"));

        return dto;
    }
}