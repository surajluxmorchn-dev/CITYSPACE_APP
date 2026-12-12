package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.AdminGlobalCommissionDao;
import app.entity.AdminGlobalCommission;
import app.mapper.AdminGlobalCommissionRowMapper;

@Repository
public class AdminGlobalCommissionDaoImpl
        implements AdminGlobalCommissionDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminGlobalCommissionRowMapper rowMapper;

    @Value("${admin.global.commission.get.all}")
    private String getAllSql;

    @Value("${admin.global.commission.get.by.id}")
    private String getByIdSql;

    @Value("${admin.global.commission.insert}")
    private String insertSql;

    @Value("${admin.global.commission.update}")
    private String updateSql;

    @Value("${admin.global.commission.update.status}")
    private String updateStatusSql;

    @Value("${admin.global.commission.delete}")
    private String deleteSql;

    public AdminGlobalCommissionDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminGlobalCommissionRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminGlobalCommission> getAllCommissions() {
        return jdbcTemplate.query(getAllSql, rowMapper);
    }

    @Override
    public Optional<AdminGlobalCommission> getCommissionById(
            Long commissionId) {
        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(
                            getByIdSql, rowMapper, commissionId));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public AdminGlobalCommission saveCommission(
            AdminGlobalCommission commission) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, commission.getCommissionType());
            ps.setBigDecimal(2, commission.getCommissionValue());
            ps.setString(3, commission.getAppliesTo());
            ps.setObject(4, commission.getEffectiveFrom());
            ps.setString(5, commission.getStatus());
            ps.setString(6, commission.getCreatedBy());

            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            commission.setCommissionId(keyHolder.getKey().longValue());
        }

        return getCommissionById(commission.getCommissionId())
                .orElse(commission);
    }
    @Override
    public boolean updateCommission(AdminGlobalCommission commission) {
        return jdbcTemplate.update(
            updateSql,
            commission.getCommissionType(),
            commission.getCommissionValue(),
            commission.getAppliesTo(),
            commission.getEffectiveFrom(),
            commission.getUpdatedBy(),
            commission.getCommissionId()
        ) > 0;
    }

    @Override
    public boolean updateCommissionStatus(
            Long commissionId, String status, String updatedBy) {

        return jdbcTemplate.update(
                updateStatusSql,
                status,
                updatedBy,
                commissionId
        ) > 0;
    }

    @Override
    public boolean deleteCommission(Long commissionId) {
        return jdbcTemplate.update(deleteSql, commissionId) > 0;
    }
}