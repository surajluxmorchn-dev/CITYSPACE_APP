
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

import app.dao.AdminDao;
import app.entity.Admin;
import app.mapper.AdminRowMapper;

@Repository
public class AdminDaoImpl implements AdminDao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminRowMapper rowMapper;

    @Value("${admin.get.all}")
    private String getAllQuery;

    @Value("${admin.count}")
    private String countQuery;

    @Value("${admin.export.all}")
    private String exportAllQuery;

    @Value("${admin.get.by.id}")
    private String getByIdQuery;

    @Value("${admin.get.by.email}")
    private String getByEmailQuery;

    @Value("${admin.role.get.id.by.name}")
    private String getRoleIdByNameQuery;

    @Value("${admin.role.is.active}")
    private String isRoleActiveQuery;

    @Value("${admin.role.get.name.by.id}")
    private String getRoleNameByIdQuery;

    @Value("${admin.insert}")
    private String insertQuery;

    @Value("${admin.update}")
    private String updateQuery;

    @Value("${admin.update.password}")
    private String updatePasswordQuery;

    @Value("${admin.update.status}")
    private String updateStatusQuery;

    @Value("${admin.delete}")
    private String deleteQuery;

    @Value("${admin.summary}")
    private String summaryQuery;

    public AdminDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<Admin> getAllAdmins(
            String role,
            String status,
            String keyword,
            int limit,
            int offset) {

        return jdbcTemplate.query(
                getAllQuery,
                rowMapper,
                role, role,
                status, status,
                keyword, keyword, keyword,
                limit, offset
        );
    }

    @Override
    public long countAdmins(
            String role,
            String status,
            String keyword) {

        Long count = jdbcTemplate.queryForObject(
                countQuery,
                Long.class,
                role, role,
                status, status,
                keyword, keyword, keyword
        );

        return count != null ? count : 0L;
    }

    // Export admins without pagination
    @Override
    public List<Admin> exportAdmins(
            String role,
            String status,
            String keyword) {

        return jdbcTemplate.query(
                exportAllQuery,
                rowMapper,
                role, role,
                status, status,
                keyword, keyword, keyword
        );
    }

    @Override
    public Optional<Admin> getAdminById(Long adminId) {

        List<Admin> admins = jdbcTemplate.query(
                getByIdQuery,
                rowMapper,
                adminId
        );

        return admins.stream().findFirst();
    }

    @Override
    public Optional<Admin> getAdminByEmail(String email) {

        List<Admin> admins = jdbcTemplate.query(
                getByEmailQuery,
                rowMapper,
                email
        );

        return admins.stream().findFirst();
    }

    @Override
    public Optional<Long> getRoleIdByName(String roleName) {

        List<Long> roleIds = jdbcTemplate.query(
                getRoleIdByNameQuery,
                (rs, rowNum) -> {
                    long id = rs.getLong("role_id");
                    return rs.wasNull() ? null : id;
                },
                roleName
        );

        return roleIds.stream()
                .filter(id -> id != null)
                .findFirst();
    }

    @Override
    public boolean isRoleActive(Long roleId) {

        Integer count = jdbcTemplate.queryForObject(
                isRoleActiveQuery,
                Integer.class,
                roleId
        );

        return count != null && count > 0;
    }

    @Override
    public Optional<String> getRoleNameById(Long roleId) {

        List<String> roleNames = jdbcTemplate.query(
                getRoleNameByIdQuery,
                (rs, rowNum) -> rs.getString("role_name"),
                roleId
        );

        return roleNames.stream().findFirst();
    }

    @Override
    public Admin saveAdmin(Admin admin) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertQuery,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, admin.getAdminName());
            ps.setString(2, admin.getEmail());
            ps.setString(3, admin.getPassword());
            ps.setObject(4, admin.getEmailVerified());
            ps.setString(5, admin.getRole());
            ps.setObject(6, admin.getRoleId());
            ps.setString(7, admin.getStatus());
            ps.setString(8, admin.getCreatedBy());

            return ps;

        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException(
                    "Unable to retrieve generated admin ID"
            );
        }

        return getAdminById(generatedId.longValue())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Admin created but could not be retrieved"
                        )
                );
    }

    @Override
    public boolean updateAdmin(Admin admin) {

        return jdbcTemplate.update(
                updateQuery,
                admin.getAdminName(),
                admin.getEmail(),
                admin.getEmailVerified(),
                admin.getRole(),
                admin.getRoleId(),
                admin.getStatus(),
                admin.getUpdatedBy(),
                admin.getAdminId()
        ) > 0;
    }

    @Override
    public boolean updateAdminPassword(
            Long adminId,
            String password) {

        return jdbcTemplate.update(
                updatePasswordQuery,
                password,
                adminId
        ) > 0;
    }

    @Override
    public boolean updateAdminStatus(
            Long adminId,
            String status,
            String updatedBy) {

        return jdbcTemplate.update(
                updateStatusQuery,
                status,
                updatedBy,
                adminId
        ) > 0;
    }

    @Override
    public boolean deleteAdmin(Long adminId) {

        return jdbcTemplate.update(
                deleteQuery,
                adminId
        ) > 0;
    }

    @Override
    public int[] getAdminSummary() {

        return jdbcTemplate.queryForObject(
                summaryQuery,
                (rs, rowNum) -> new int[] {
                        rs.getInt("total_users"),
                        rs.getInt("active_users"),
                        rs.getInt("inactive_users"),
                        rs.getInt("admins")
                }
        );
    }
    
    @Override
    public Optional<Admin> findByEmail(String email) {
        return getAdminByEmail(email);
    }

    @Override
    public boolean updatePassword(Long adminId, String password) {
        return updateAdminPassword(adminId, password);
    }
}
