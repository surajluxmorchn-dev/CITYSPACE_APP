
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ResourceBundle;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.BookingAttendeeDao;
import app.entity.BookingAttendee;

@Repository
public class BookingAttendeeDaoImpl implements BookingAttendeeDao {

    private final JdbcTemplate jdbcTemplate;

    private final ResourceBundle sqlProperties =
            ResourceBundle.getBundle("SQL");

    public BookingAttendeeDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long saveAttendee(BookingAttendee attendee) {

        String sql = sqlProperties.getString("INSERT_BOOKING_ATTENDEE");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, attendee.getBookingId());
            ps.setString(2, attendee.getFullName());
            ps.setString(3, attendee.getEmail());
            ps.setString(4, attendee.getPhoneNumber());
            ps.setString(5, attendee.getSpecialRequests());

            return ps;

        }, keyHolder);

        return keyHolder.getKey().longValue();
    }
}
