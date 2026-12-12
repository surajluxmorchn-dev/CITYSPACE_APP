package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.AdminVendorCommissionRuleDao;
import app.entity.AdminVendorCommissionRule;
import app.mapper.AdminVendorCommissionRuleRowMapper;

@Repository
public class AdminVendorCommissionRuleDaoImpl
        implements AdminVendorCommissionRuleDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminVendorCommissionRuleRowMapper rowMapper;

    @Value("${admin.vendor.commission.get.all}")
    private String getAllSql;

    @Value("${admin.vendor.commission.get.by.id}")
    private String getByIdSql;

    @Value("${admin.vendor.commission.get.by.vendor}")
    private String getByVendorSql;

    @Value("${admin.vendor.commission.insert}")
    private String insertSql;

    @Value("${admin.vendor.commission.update}")
    private String updateSql;

    @Value("${admin.vendor.commission.update.status}")
    private String updateStatusSql;

    @Value("${admin.vendor.commission.delete}")
    private String deleteSql;

    public AdminVendorCommissionRuleDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminVendorCommissionRuleRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminVendorCommissionRule> getAllRules() {
        return jdbcTemplate.query(getAllSql, rowMapper);
    }

    @Override
    public AdminVendorCommissionRule getRuleById(Long ruleId) {
        List<AdminVendorCommissionRule> results =
                jdbcTemplate.query(getByIdSql, rowMapper, ruleId);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<AdminVendorCommissionRule> getRulesByVendorId(String vendorId) {
        return jdbcTemplate.query(getByVendorSql, rowMapper, vendorId);
    }

    @Override
    public AdminVendorCommissionRule saveRule(AdminVendorCommissionRule rule) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, rule.getVendorId());
            ps.setString(2, rule.getCommissionType());
            ps.setBigDecimal(3, rule.getCommissionValue());
            ps.setString(4, rule.getAppliesTo());
            ps.setObject(5, rule.getEffectiveFrom());
            ps.setString(6, rule.getStatus());
            ps.setString(7, rule.getCreatedBy());

            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException("Unable to generate commission rule ID");
        }

        return getRuleById(key.longValue());
    }

    @Override
    public boolean updateRule(AdminVendorCommissionRule rule) {

        return jdbcTemplate.update(
                updateSql,
                rule.getVendorId(),
                rule.getCommissionType(),
                rule.getCommissionValue(),
                rule.getAppliesTo(),
                rule.getEffectiveFrom(),
                rule.getUpdatedBy(),
                rule.getRuleId()
        ) > 0;
    }

    @Override
    public boolean updateRuleStatus(Long ruleId, String status, String updatedBy) {
        return jdbcTemplate.update(
                updateStatusSql,
                status,
                updatedBy,
                ruleId
        ) > 0;
    }

    @Override
    public boolean deleteRule(Long ruleId) {
        return jdbcTemplate.update(deleteSql, ruleId) > 0;
    }
}