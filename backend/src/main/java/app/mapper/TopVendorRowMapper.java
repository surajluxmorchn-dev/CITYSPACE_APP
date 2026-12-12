package app.mapper;

import app.dto.TopVendorRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.top. */
@Component
public class TopVendorRowMapper implements RowMapper<TopVendorRow> {

    @Override
    public TopVendorRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        TopVendorRow row = new TopVendorRow();
        row.setRank(rs.getLong("rank"));
        row.setVendorId(rs.getString("vendorId"));
        row.setVendorName(rs.getString("vendorName"));
        row.setCategory(rs.getString("category"));
        row.setAcquisitionSource(rs.getString("acquisitionSource"));
        row.setTotalEarningsInr(rs.getBigDecimal("totalEarningsInr"));
        return row;
    }
}