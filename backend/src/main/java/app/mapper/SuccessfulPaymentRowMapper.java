package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.SuccessfulPaymentLogDTO;

public class SuccessfulPaymentRowMapper
        implements RowMapper<SuccessfulPaymentLogDTO> {

    @Override
    public SuccessfulPaymentLogDTO mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        SuccessfulPaymentLogDTO payment = new SuccessfulPaymentLogDTO();

        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setOrderId(rs.getString("order_id"));
        payment.setCustomerName(rs.getString("customer_name"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setGateway(rs.getString("gateway"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setCurrency(rs.getString("currency"));
        payment.setStatus(rs.getString("status"));
        payment.setPaymentDate(
                rs.getTimestamp("created_at").toLocalDateTime());

        return payment;
    }
}
