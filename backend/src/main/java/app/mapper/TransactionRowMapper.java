package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.TransactionLogDTO;

public class TransactionRowMapper implements RowMapper<TransactionLogDTO> {

    @Override
    public TransactionLogDTO mapRow(ResultSet rs, int rowNum) throws SQLException {

        TransactionLogDTO transaction = new TransactionLogDTO();

        transaction.setTransactionId(rs.getString("transaction_id"));
        transaction.setCustomerName(rs.getString("customer_name"));
        transaction.setCustomerEmail(rs.getString("customer_email"));
        transaction.setGateway(rs.getString("gateway"));
        transaction.setPaymentMethod(rs.getString("payment_method"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setCurrency(rs.getString("currency"));
        transaction.setStatus(rs.getString("status"));
        transaction.setTransactionDate(
                rs.getTimestamp("created_at").toLocalDateTime());

        return transaction;
    }
}

