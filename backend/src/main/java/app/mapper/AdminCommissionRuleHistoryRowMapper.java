package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminCommissionRuleHistory;

@Component
public class AdminCommissionRuleHistoryRowMapper
        implements RowMapper<AdminCommissionRuleHistory> {

    @Override
    public AdminCommissionRuleHistory mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AdminCommissionRuleHistory history = new AdminCommissionRuleHistory();

        history.setHistoryId(rs.getLong("history_id"));
        history.setRuleScope(rs.getString("rule_scope"));
        history.setRuleId(rs.getLong("rule_id"));
        history.setVendorId(rs.getString("vendor_id"));
        history.setActionType(rs.getString("action_type"));

        history.setOldCommissionType(rs.getString("old_commission_type"));
        history.setNewCommissionType(rs.getString("new_commission_type"));
        history.setOldCommissionValue(rs.getBigDecimal("old_commission_value"));
        history.setNewCommissionValue(rs.getBigDecimal("new_commission_value"));
        history.setOldAppliesTo(rs.getString("old_applies_to"));
        history.setNewAppliesTo(rs.getString("new_applies_to"));
        history.setOldStatus(rs.getString("old_status"));
        history.setNewStatus(rs.getString("new_status"));

        if (rs.getDate("old_effective_from") != null) {
            history.setOldEffectiveFrom(
                    rs.getDate("old_effective_from").toLocalDate());
        }

        if (rs.getDate("new_effective_from") != null) {
            history.setNewEffectiveFrom(
                    rs.getDate("new_effective_from").toLocalDate());
        }

        history.setChangedBy(rs.getString("changed_by"));

        if (rs.getTimestamp("changed_at") != null) {
            history.setChangedAt(
                    rs.getTimestamp("changed_at").toLocalDateTime());
        }

        return history;
    }
}