package app.mapper;

import app.dto.BookingStatusRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.category. */
@Component
public class BookingStatusRowMapper implements RowMapper<BookingStatusRow> {

    @Override
    public BookingStatusRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        BookingStatusRow row = new BookingStatusRow();
        row.setCategory(rs.getString("category"));
        row.setCompleted(rs.getLong("completed"));
        row.setPending(rs.getLong("pending"));
        row.setCancelled(rs.getLong("cancelled"));
        return row;
    }
}