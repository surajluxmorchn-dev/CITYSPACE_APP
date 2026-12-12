package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.AdminPermissionDao;
import app.entity.AdminPermission;
import app.mapper.AdminPermissionRowMapper;

@Repository
public class AdminPermissionDaoImpl implements AdminPermissionDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminPermissionRowMapper rowMapper;

    @Value("${admin.permission.get.all}")
    private String getAllPermissionsSql;

    @Value("${admin.permission.get.by.role}")
    private String getPermissionsByRoleSql;

    @Value("${admin.permission.get.by.id}")
    private String getPermissionByIdSql;

    @Value("${admin.permission.get.by.key}")
    private String getPermissionByKeySql;

    @Value("${admin.permission.insert}")
    private String insertPermissionSql;

    public AdminPermissionDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminPermissionRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminPermission> getAllPermissions() {
        return jdbcTemplate.query(getAllPermissionsSql, rowMapper);
    }

    @Override
    public List<AdminPermission> getPermissionsByRoleId(Long roleId) {
        return jdbcTemplate.query(
                getPermissionsByRoleSql,
                rowMapper,
                roleId
        );
    }

    @Override
    public Optional<AdminPermission> getPermissionById(Long permissionId) {
        List<AdminPermission> permissions = jdbcTemplate.query(
                getPermissionByIdSql,
                rowMapper,
                permissionId
        );

        return permissions.stream().findFirst();
    }

    @Override
    public Optional<AdminPermission> getPermissionByKey(String permissionKey) {
        List<AdminPermission> permissions = jdbcTemplate.query(
                getPermissionByKeySql,
                rowMapper,
                permissionKey
        );

        return permissions.stream().findFirst();
    }

    @Override
    public AdminPermission savePermission(AdminPermission permission) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertPermissionSql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, permission.getPermissionName());
            ps.setString(2, permission.getPermissionKey());
            ps.setString(3, permission.getModuleName());
            ps.setString(4, permission.getDescription());

            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            permission.setPermissionId(keyHolder.getKey().longValue());
        }

        return permission;
    }
}