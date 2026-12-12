package app.mapper;

import app.dto.KpiMetric;
import app.dto.VendorSummaryResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.summary. */
@Component
public class VendorSummaryRowMapper implements RowMapper<VendorSummaryResponse> {

    @Override
    public VendorSummaryResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        VendorSummaryResponse row = new VendorSummaryResponse();
        row.setTotalVendors(metric(rs.getObject("totalVendors", Long.class)));
        row.setActiveVendors(metric(rs.getObject("activeVendors", Long.class)));
        row.setTotalVendorEarningsInr(metric(rs.getBigDecimal("totalVendorEarningsInr")));
        row.setAverageFulfillmentRate(metric(rs.getBigDecimal("averageFulfillmentRate")));
        return row;
    }

    private static <T> KpiMetric<T> metric(T value) {
        KpiMetric<T> metric = new KpiMetric<>();
        metric.setValue(value);
        return metric;
    }
}