package app.mapper;

import app.dto.KpiMetric;
import app.dto.SalesSummaryResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from sales.summary. */
@Component
public class SalesSummaryRowMapper implements RowMapper<SalesSummaryResponse> {

	@Override
	public SalesSummaryResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
		SalesSummaryResponse row = new SalesSummaryResponse();
		row.setTotalSalesInr(metric(rs.getBigDecimal("totalSalesInr")));
		row.setItemsSold(metric(rs.getObject("itemsSold", Long.class)));
		row.setAverageOrderValueInr(metric(rs.getBigDecimal("averageOrderValueInr")));
		row.setPromotionDrivenSalesInr(metric(rs.getBigDecimal("promotionDrivenSalesInr")));
		row.setPaidBookings(rs.getLong("paidBookings"));
		return row;
	}

	private static <T> KpiMetric<T> metric(T value) {
		KpiMetric<T> metric = new KpiMetric<>();
		metric.setValue(value);
		return metric;
	}
}