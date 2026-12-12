package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.AdminBookingRowResponse;

@Component
public class AdminBookingRowMapper implements RowMapper<AdminBookingRowResponse> {

    @Override
    public AdminBookingRowResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AdminBookingRowResponse booking = new AdminBookingRowResponse();

        booking.setBookingId(rs.getString("booking_id"));
        booking.setModule(rs.getString("module"));
        booking.setBookingType(rs.getString("booking_type"));
        booking.setUserId(rs.getString("user_id"));
        booking.setUserName(rs.getString("user_name"));
        booking.setSubjectName(rs.getString("subject_name"));
        booking.setSubjectDescription(rs.getString("subject_description"));
        booking.setBookedAt(rs.getObject("booked_at", LocalDateTime.class));
        booking.setBookingDate(rs.getObject("booking_date", LocalDate.class));
        booking.setBookingTime(rs.getObject("booking_time", LocalTime.class));
        booking.setAmount(rs.getBigDecimal("amount"));
        booking.setBookingStatus(rs.getString("booking_status"));

        return booking;
    }
}