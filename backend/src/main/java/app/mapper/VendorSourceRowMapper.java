package app.mapper;

import app.dto.VendorSourceRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from vendor.source. */
@Component
public class VendorSourceRowMapper implements RowMapper<VendorSourceRow> {

    @Override
    public VendorSourceRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        VendorSourceRow row = new VendorSourceRow();
        row.setSource(rs.getString("source"));
        row.setBookingCount(rs.getLong("bookingCount"));
        return row;
    }
}