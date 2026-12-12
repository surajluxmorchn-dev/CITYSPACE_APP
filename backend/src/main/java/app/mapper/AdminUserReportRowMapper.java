
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.AdminUserReportDto;

public class AdminUserReportRowMapper
        implements RowMapper<AdminUserReportDto> {

    @Override
    public AdminUserReportDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminUserReportDto dto = new AdminUserReportDto();

        dto.setPeriod(rs.getString("period"));
        dto.setActiveUsers(rs.getLong("active_users"));
        dto.setNewUsers(rs.getLong("new_users"));
        dto.setReturningUsers(rs.getLong("returning_users"));
        dto.setRetentionUsers(rs.getLong("retention_users"));

        return dto;
    }
}
