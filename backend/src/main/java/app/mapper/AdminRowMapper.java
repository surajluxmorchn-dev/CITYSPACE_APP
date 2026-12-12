package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Admin;

@Component
public class AdminRowMapper implements RowMapper<Admin> {

    @Override
    public Admin mapRow(ResultSet rs, int rowNum) throws SQLException {

        Admin admin = new Admin();

        admin.setAdminId(rs.getLong("admin_id"));
        admin.setAdminName(rs.getString("admin_name"));
        admin.setEmail(rs.getString("email"));
        admin.setEmailVerified(rs.getBoolean("email_verified"));

        admin.setRole(rs.getString("role"));

        // Map role_id while preserving NULL values
        long roleId = rs.getLong("role_id");
        admin.setRoleId(rs.wasNull() ? null : roleId);

        admin.setStatus(rs.getString("status"));

        admin.setCreatedAt(
            rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null
        );

        admin.setUpdatedAt(
            rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime()
                : null
        );

        admin.setCreatedBy(rs.getString("created_by"));
        admin.setUpdatedBy(rs.getString("updated_by"));

        return admin;
    }
}