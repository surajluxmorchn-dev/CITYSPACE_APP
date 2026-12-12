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

import app.dao.AdminRoleDao;
import app.entity.AdminRole;
import app.mapper.AdminRoleRowMapper;

@Repository
public class AdminRoleDaoImpl implements AdminRoleDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminRoleRowMapper rowMapper;

    @Value("${admin.role.get.all}")
    private String getAllRolesSql;

    @Value("${admin.role.get.by.id}")
    private String getRoleByIdSql;

    @Value("${admin.role.get.by.name}")
    private String getRoleByNameSql;

    @Value("${admin.role.insert}")
    private String insertRoleSql;

    @Value("${admin.role.update}")
    private String updateRoleSql;

    @Value("${admin.role.delete}")
    private String deleteRoleSql;

    public AdminRoleDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminRoleRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }
    @Value("${admin.role.is.assigned}")
    private String isRoleAssignedSql;

    @Override
    public boolean isRoleAssigned(Long roleId) {
        Integer count = jdbcTemplate.queryForObject(
                isRoleAssignedSql,
                Integer.class,
                roleId
        );

        return count != null && count > 0;
    }

    @Override
    public List<AdminRole> getAllRoles(String status, String keyword) {
        return jdbcTemplate.query(
                getAllRolesSql,
                rowMapper,
                status, status,
                keyword, keyword, keyword
        );
    }

    @Override
    public Optional<AdminRole> getRoleById(Long roleId) {
        List<AdminRole> roles = jdbcTemplate.query(
                getRoleByIdSql, rowMapper, roleId);

        return roles.stream().findFirst();
    }

    @Override
    public Optional<AdminRole> getRoleByName(String roleName) {
        List<AdminRole> roles = jdbcTemplate.query(
                getRoleByNameSql, rowMapper, roleName);

        return roles.stream().findFirst();
    }

    @Override
    public AdminRole saveRole(AdminRole role) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertRoleSql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, role.getRoleName());
            ps.setString(2, role.getDescription());
            ps.setString(3, role.getStatus());
            ps.setString(4, role.getCreatedBy());

            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            role.setRoleId(keyHolder.getKey().longValue());
        }

        return role;
    }

    @Override
    public boolean updateRole(AdminRole role) {
        return jdbcTemplate.update(
                updateRoleSql,
                role.getRoleName(),
                role.getDescription(),
                role.getStatus(),
                role.getUpdatedBy(),
                role.getRoleId()
        ) > 0;
    }

    @Override
    public boolean deleteRole(Long roleId) {
        return jdbcTemplate.update(deleteRoleSql, roleId) > 0;
    }
}