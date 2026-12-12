package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.GatewayAnalytics;

@Component
public class GatewayAnalyticsMapper implements RowMapper<GatewayAnalytics> {

    @Override
    public GatewayAnalytics mapRow(ResultSet rs, int rowNum) throws SQLException {

        GatewayAnalytics dto = new GatewayAnalytics();

        dto.setPaymentGateway(
                rs.getString("payment_gateway")
        );

        dto.setTransactionCount(
                rs.getLong("transaction_count")
        );

        dto.setTotalAmount(
                rs.getBigDecimal("total_amount")
        );

        return dto;
    }
}