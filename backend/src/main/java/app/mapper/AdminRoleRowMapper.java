package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminRole;

@Component
public class AdminRoleRowMapper implements RowMapper<AdminRole> {

    @Override
    public AdminRole mapRow(ResultSet rs, int rowNum) throws SQLException {

        AdminRole role = new AdminRole();

        role.setRoleId(rs.getLong("role_id"));
        role.setRoleName(rs.getString("role_name"));
        role.setDescription(rs.getString("description"));
        role.setStatus(rs.getString("status"));
        role.setCreatedBy(rs.getString("created_by"));
        role.setUpdatedBy(rs.getString("updated_by"));

        if (rs.getTimestamp("created_at") != null) {
            role.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            role.setUpdatedAt(
                rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return role;
    }
}
