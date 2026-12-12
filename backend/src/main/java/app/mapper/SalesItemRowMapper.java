package app.mapper;

import app.dto.SalesItemRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from sales.items. */
@Component
public class SalesItemRowMapper implements RowMapper<SalesItemRow> {

	@Override
	public SalesItemRow mapRow(ResultSet rs, int rowNum) throws SQLException {
		SalesItemRow row = new SalesItemRow();
		row.setRank(rs.getLong("rank"));
		row.setItemId(rs.getString("itemId"));
		row.setItemName(rs.getString("itemName"));
		row.setCategory(rs.getString("category"));
		row.setPaidBookingCount(rs.getLong("paidBookingCount"));
		row.setUnitsSold(rs.getObject("unitsSold", Long.class));
		row.setSalesInr(rs.getBigDecimal("salesInr"));
		row.setAverageOrderValueInr(rs.getBigDecimal("averageOrderValueInr"));
		row.setPromotionSalesInr(rs.getBigDecimal("promotionSalesInr"));
		row.setRating(rs.getBigDecimal("rating"));
		return row;
	}
}