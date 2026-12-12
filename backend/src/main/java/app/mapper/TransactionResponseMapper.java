package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.TransactionResponse;

@Component
public class TransactionResponseMapper implements RowMapper<TransactionResponse> {

    @Override
    public TransactionResponse mapRow(ResultSet rs, int rowNum) throws SQLException {

        TransactionResponse dto = new TransactionResponse();

        dto.setPaymentId(rs.getString("payment_id"));

        dto.setTransactionId(rs.getString("razorpay_payment_id"));

        dto.setBookingId(rs.getString("booking_id"));

        dto.setCustomerName(rs.getString("user_name"));

        dto.setCustomerEmail(rs.getString("email"));

        dto.setPaymentType(rs.getString("payment_type"));

        dto.setAmount(rs.getBigDecimal("amount"));

        dto.setPaymentStatus(rs.getString("payment_status"));

        Timestamp paymentDate = rs.getTimestamp("created_at");

        if (paymentDate != null) {
            dto.setPaymentDate(paymentDate.toLocalDateTime());
        }

        return dto;
    }
}