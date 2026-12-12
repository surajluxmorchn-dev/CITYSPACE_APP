package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.AdminRevenueDto;

@Component
public class AdminRevenueRowMapper
        implements RowMapper<AdminRevenueDto> {

    @Override
    public AdminRevenueDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminRevenueDto dto = new AdminRevenueDto();

        dto.setPeriod(rs.getString("period"));

        dto.setFinancialEarnings(
                rs.getBigDecimal("financial_earnings"));

        dto.setRefunds(
                rs.getBigDecimal("refunds"));

        BigDecimal conversionRate =
                rs.getBigDecimal("conversion_rate");

        dto.setConversionRate(
                conversionRate.stripTrailingZeros().toPlainString() + "%"
        );

        return dto;
    }
}