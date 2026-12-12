package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.AdminBookingReportsDto;

public class AdminBookingReportsRowMapper
        implements RowMapper<AdminBookingReportsDto> {

    @Override
    public AdminBookingReportsDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminBookingReportsDto dto = new AdminBookingReportsDto();

        dto.setBookingId(rs.getString("booking_id"));
        dto.setDateAndTime(rs.getString("date_and_time"));
        dto.setModule(rs.getString("module"));
        dto.setAmount(rs.getDouble("amount"));
        dto.setStatus(rs.getString("status"));

        return dto;
    }
}