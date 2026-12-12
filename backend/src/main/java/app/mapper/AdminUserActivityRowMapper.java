
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.AdminUserActivityDto;

public class AdminUserActivityRowMapper
        implements RowMapper<AdminUserActivityDto> {

    @Override
    public AdminUserActivityDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminUserActivityDto dto = new AdminUserActivityDto();

        dto.setUsers(rs.getString("user_name"));
        dto.setAction(rs.getString("action"));
        dto.setSource(rs.getString("source"));

        return dto;
    }
}
