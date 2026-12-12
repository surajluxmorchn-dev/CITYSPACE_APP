
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.BookingAttendee;

public class BookingAttendeeRowMapper implements RowMapper<BookingAttendee> {

    @Override
    public BookingAttendee mapRow(ResultSet rs, int rowNum) throws SQLException {

        BookingAttendee attendee = new BookingAttendee();

        attendee.setAttendeeId(rs.getLong("attendee_id"));
        attendee.setBookingId(rs.getString("booking_id"));
        attendee.setFullName(rs.getString("full_name"));
        attendee.setEmail(rs.getString("email"));
        attendee.setPhoneNumber(rs.getString("phone_number"));
        attendee.setSpecialRequests(rs.getString("special_requests"));

        return attendee;
    }
}
