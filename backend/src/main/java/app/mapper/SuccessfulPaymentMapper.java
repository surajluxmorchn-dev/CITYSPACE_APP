package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.SuccessfulPayment;

@Component
public class SuccessfulPaymentMapper implements RowMapper<SuccessfulPayment> {

    @Override
    public SuccessfulPayment mapRow(ResultSet rs, int rowNum) throws SQLException {

        SuccessfulPayment dto = new SuccessfulPayment();

        dto.setPaymentDate(
                rs.getTimestamp("created_at") != null
                        ? rs.getTimestamp("created_at").toLocalDateTime()
                        : null
        );

        dto.setTransactionId(rs.getString("razorpay_payment_id"));

        // payment_id is exposed as orderId in the existing API
        dto.setOrderId(rs.getString("payment_id"));

        dto.setCustomerName(rs.getString("customer_name"));

        dto.setPaymentType(rs.getString("payment_type"));

        dto.setAmount(rs.getBigDecimal("amount"));

        dto.setPaymentStatus(rs.getString("payment_status"));

        return dto;
    }
}