package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminVendorCommissionRule;

@Component
public class AdminVendorCommissionRuleRowMapper
        implements RowMapper<AdminVendorCommissionRule> {

    @Override
    public AdminVendorCommissionRule mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AdminVendorCommissionRule rule = new AdminVendorCommissionRule();

        rule.setRuleId(rs.getLong("rule_id"));
        rule.setVendorId(rs.getString("vendor_id"));
        rule.setCommissionType(rs.getString("commission_type"));
        rule.setCommissionValue(rs.getBigDecimal("commission_value"));
        rule.setAppliesTo(rs.getString("applies_to"));

        if (rs.getDate("effective_from") != null) {
            rule.setEffectiveFrom(rs.getDate("effective_from").toLocalDate());
        }

        rule.setStatus(rs.getString("status"));
        rule.setCreatedBy(rs.getString("created_by"));
        rule.setUpdatedBy(rs.getString("updated_by"));

        if (rs.getTimestamp("created_at") != null) {
            rule.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            rule.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return rule;
    }
}
