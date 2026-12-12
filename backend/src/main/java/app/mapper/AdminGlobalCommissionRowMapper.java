package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminGlobalCommission;

@Component
public class AdminGlobalCommissionRowMapper
        implements RowMapper<AdminGlobalCommission> {

    @Override
    public AdminGlobalCommission mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AdminGlobalCommission commission = new AdminGlobalCommission();

        commission.setCommissionId(rs.getLong("commission_id"));
        commission.setCommissionType(rs.getString("commission_type"));
        commission.setCommissionValue(rs.getBigDecimal("commission_value"));
        commission.setAppliesTo(rs.getString("applies_to"));

        if (rs.getDate("effective_from") != null) {
            commission.setEffectiveFrom(
                    rs.getDate("effective_from").toLocalDate());
        }

        commission.setStatus(rs.getString("status"));
        commission.setCreatedBy(rs.getString("created_by"));
        commission.setUpdatedBy(rs.getString("updated_by"));

        if (rs.getTimestamp("created_at") != null) {
            commission.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            commission.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return commission;
    }
}