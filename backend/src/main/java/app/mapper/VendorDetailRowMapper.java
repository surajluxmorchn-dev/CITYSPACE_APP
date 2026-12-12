package app.mapper;

import app.dto.VendorDetailRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.details. */
@Component
public class VendorDetailRowMapper implements RowMapper<VendorDetailRow> {

	@Override
	public VendorDetailRow mapRow(ResultSet rs, int rowNum) throws SQLException {
		VendorDetailRow row = new VendorDetailRow();
		row.setVendorId(rs.getString("vendorId"));
		row.setVendorName(rs.getString("vendorName"));
		row.setCategory(rs.getString("category"));
		row.setTotalBookings(rs.getLong("totalBookings"));
		row.setTotalEarningsInr(rs.getBigDecimal("totalEarningsInr"));
		row.setFulfillmentRate(rs.getBigDecimal("fulfillmentRate"));
		row.setCancellationRate(rs.getBigDecimal("cancellationRate"));
		row.setRating(rs.getBigDecimal("rating"));
		return row;
	}
}