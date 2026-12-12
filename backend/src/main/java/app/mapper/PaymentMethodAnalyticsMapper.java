package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PaymentMethodAnalytics;

@Component
public class PaymentMethodAnalyticsMapper implements RowMapper<PaymentMethodAnalytics> {

    @Override
    public PaymentMethodAnalytics mapRow(ResultSet rs, int rowNum) throws SQLException {

        PaymentMethodAnalytics dto = new PaymentMethodAnalytics();

        dto.setPaymentType(rs.getString("payment_type"));

        dto.setTotalPayments(rs.getLong("total_payments"));

        dto.setTotalAmount(rs.getBigDecimal("total_amount"));

        dto.setPercentage(rs.getBigDecimal("percentage"));

        return dto;
    }
}