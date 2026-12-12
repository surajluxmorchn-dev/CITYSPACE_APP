package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.AdminCommissionRuleHistoryDao;
import app.entity.AdminCommissionRuleHistory;
import app.mapper.AdminCommissionRuleHistoryRowMapper;

@Repository
public class AdminCommissionRuleHistoryDaoImpl
        implements AdminCommissionRuleHistoryDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminCommissionRuleHistoryRowMapper rowMapper;

    @Value("${admin.commission.history.get.all}")
    private String getAllSql;

    @Value("${admin.commission.history.get.by.id}")
    private String getByIdSql;

    @Value("${admin.commission.history.get.by.scope}")
    private String getByScopeSql;

    @Value("${admin.commission.history.get.by.rule}")
    private String getByRuleSql;

    @Value("${admin.commission.history.get.by.vendor}")
    private String getByVendorSql;

    @Value("${admin.commission.history.get.by.action}")
    private String getByActionSql;

    @Value("${admin.commission.history.get.by.date}")
    private String getByDateSql;

    @Value("${admin.commission.history.insert}")
    private String insertSql;

    public AdminCommissionRuleHistoryDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminCommissionRuleHistoryRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminCommissionRuleHistory> getAllHistory() {
        return jdbcTemplate.query(getAllSql, rowMapper);
    }

    @Override
    public AdminCommissionRuleHistory getHistoryById(Long historyId) {
        List<AdminCommissionRuleHistory> result =
                jdbcTemplate.query(getByIdSql, rowMapper, historyId);

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<AdminCommissionRuleHistory> getHistoryByScope(String ruleScope) {
        return jdbcTemplate.query(getByScopeSql, rowMapper, ruleScope);
    }

    @Override
    public List<AdminCommissionRuleHistory> getHistoryByRule(
            String ruleScope, Long ruleId) {
        return jdbcTemplate.query(getByRuleSql, rowMapper, ruleScope, ruleId);
    }

    @Override
    public List<AdminCommissionRuleHistory> getHistoryByVendor(String vendorId) {
        return jdbcTemplate.query(getByVendorSql, rowMapper, vendorId);
    }

    @Override
    public List<AdminCommissionRuleHistory> getHistoryByAction(String actionType) {
        return jdbcTemplate.query(getByActionSql, rowMapper, actionType);
    }

    @Override
    public List<AdminCommissionRuleHistory> getHistoryByDateRange(
            String fromDate, String toDate) {
        return jdbcTemplate.query(
                getByDateSql, rowMapper, fromDate, toDate);
    }

    @Override
    public void saveHistory(AdminCommissionRuleHistory history) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, history.getRuleScope());
            ps.setObject(2, history.getRuleId());
            ps.setString(3, history.getVendorId());
            ps.setString(4, history.getActionType());
            ps.setString(5, history.getOldCommissionType());
            ps.setString(6, history.getNewCommissionType());
            ps.setBigDecimal(7, history.getOldCommissionValue());
            ps.setBigDecimal(8, history.getNewCommissionValue());
            ps.setString(9, history.getOldAppliesTo());
            ps.setString(10, history.getNewAppliesTo());
            ps.setString(11, history.getOldStatus());
            ps.setString(12, history.getNewStatus());
            ps.setObject(13, history.getOldEffectiveFrom());
            ps.setObject(14, history.getNewEffectiveFrom());
            ps.setString(15, history.getChangedBy());

            return ps;
        }, keyHolder);
    }
}