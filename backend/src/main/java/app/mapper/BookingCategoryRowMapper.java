package app.mapper;

import app.dto.BookingCategoryRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.category. */
@Component
public class BookingCategoryRowMapper implements RowMapper<BookingCategoryRow> {

	@Override
	public BookingCategoryRow mapRow(ResultSet rs, int rowNum) throws SQLException {
		BookingCategoryRow row = new BookingCategoryRow();
		row.setCategory(rs.getString("category"));
		row.setBookingCount(rs.getLong("bookingCount"));
		row.setSharePercent(rs.getBigDecimal("sharePercent"));
		return row;
	}
}