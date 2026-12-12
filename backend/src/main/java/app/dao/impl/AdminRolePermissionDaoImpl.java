package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminRolePermissionDao;
import app.entity.AdminRolePermission;

@Repository
public class AdminRolePermissionDaoImpl implements AdminRolePermissionDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${admin.role.permission.get}")
    private String getRolePermissionsSql;

    @Value("${admin.role.permission.insert}")
    private String insertRolePermissionSql;

    @Value("${admin.role.permission.delete.by.role}")
    private String deleteRolePermissionsSql;

    @Value("${admin.role.permission.delete.single}")
    private String deleteSinglePermissionSql;

    private final RowMapper<AdminRolePermission> rowMapper =
            (rs, rowNum) -> {
                AdminRolePermission mapping = new AdminRolePermission();
                mapping.setId(rs.getLong("id"));
                mapping.setRoleId(rs.getLong("role_id"));
                mapping.setPermissionId(rs.getLong("permission_id"));
                return mapping;
            };

    public AdminRolePermissionDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<AdminRolePermission> getRolePermissions(Long roleId) {
        return jdbcTemplate.query(
                getRolePermissionsSql,
                rowMapper,
                roleId
        );
    }

    @Override
    @Transactional
    public boolean assignPermissions(Long roleId, List<Long> permissionIds) {

        // Remove existing mappings before inserting the new selection.
        jdbcTemplate.update(deleteRolePermissionsSql, roleId);

        if (permissionIds == null || permissionIds.isEmpty()) {
            return true;
        }

        jdbcTemplate.batchUpdate(
                insertRolePermissionSql,
                new BatchPreparedStatementSetter() {

                    @Override
                    public void setValues(
                            java.sql.PreparedStatement ps, int i)
                            throws java.sql.SQLException {

                        ps.setLong(1, roleId);
                        ps.setLong(2, permissionIds.get(i));
                    }

                    @Override
                    public int getBatchSize() {
                        return permissionIds.size();
                    }
                }
        );

        return true;
    }

    @Override
    public boolean removePermissions(Long roleId) {
        return jdbcTemplate.update(
                deleteRolePermissionsSql,
                roleId
        ) >= 0;
    }

    @Override
    public boolean removePermission(Long roleId, Long permissionId) {
        return jdbcTemplate.update(
                deleteSinglePermissionSql,
                roleId,
                permissionId
        ) > 0;
    }
}