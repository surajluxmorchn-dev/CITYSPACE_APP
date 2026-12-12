package app.mapper;

import app.dto.VendorMonthlyTrend;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.monthly. */
@Component
public class VendorMonthlyTrendRowMapper implements RowMapper<VendorMonthlyTrend> {

	@Override
	public VendorMonthlyTrend mapRow(ResultSet rs, int rowNum) throws SQLException {
		VendorMonthlyTrend row = new VendorMonthlyTrend();
		row.setMonth(rs.getString("month"));
		row.setTotalBookings(rs.getLong("totalBookings"));
		row.setTotalEarningsInr(rs.getBigDecimal("totalEarningsInr"));
		return row;
	}
} 