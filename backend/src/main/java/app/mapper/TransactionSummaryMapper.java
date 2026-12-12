package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.TransactionSummary;

@Component
public class TransactionSummaryMapper implements RowMapper<TransactionSummary> {

    @Override
    public TransactionSummary mapRow(ResultSet rs, int rowNum) throws SQLException {

        TransactionSummary dto = new TransactionSummary();

        dto.setCurrentTransactions(rs.getLong("current_transactions"));
        dto.setPreviousTransactions(rs.getLong("previous_transactions"));

        dto.setCurrentSuccessful(rs.getLong("current_successful"));
        dto.setPreviousSuccessful(rs.getLong("previous_successful"));

        dto.setCurrentVolume(rs.getBigDecimal("current_volume"));
        dto.setPreviousVolume(rs.getBigDecimal("previous_volume"));

        dto.setCurrentAverageTicket(rs.getBigDecimal("current_average_ticket"));
        dto.setPreviousAverageTicket(rs.getBigDecimal("previous_average_ticket"));

        return dto;
    }
}