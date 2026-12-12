package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.TransactionTrend;

@Component
public class TransactionTrendMapper implements RowMapper<TransactionTrend> {

    @Override
    public TransactionTrend mapRow(ResultSet rs, int rowNum) throws SQLException {

        TransactionTrend dto = new TransactionTrend();

        dto.setTransactionDate(
                rs.getDate("transaction_date").toLocalDate()
        );

        dto.setTotalTransactions(
                rs.getLong("total_transactions")
        );

        dto.setSuccessfulTransactions(
                rs.getLong("successful_transactions")
        );

        dto.setSuccessfulVolume(
                rs.getBigDecimal("successful_volume")
        );

        return dto;
    }
}