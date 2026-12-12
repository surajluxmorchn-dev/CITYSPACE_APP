package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminPermission;

@Component
public class AdminPermissionRowMapper implements RowMapper<AdminPermission> {

    @Override
    public AdminPermission mapRow(ResultSet rs, int rowNum) throws SQLException {

        AdminPermission permission = new AdminPermission();

        permission.setPermissionId(rs.getLong("permission_id"));
        permission.setPermissionName(rs.getString("permission_name"));
        permission.setPermissionKey(rs.getString("permission_key"));
        permission.setModuleName(rs.getString("module_name"));
        permission.setDescription(rs.getString("description"));

        if (rs.getTimestamp("created_at") != null) {
            permission.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return permission;
    }
}