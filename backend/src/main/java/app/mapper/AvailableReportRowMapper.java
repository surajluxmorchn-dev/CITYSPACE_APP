package app.mapper;

import app.dto.AvailableReportRow;
import app.dto.ReportKind;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from export.list. */
@Component
public class AvailableReportRowMapper implements RowMapper<AvailableReportRow> {

	@Override
	public AvailableReportRow mapRow(ResultSet rs, int rowNum) throws SQLException {
		AvailableReportRow row = new AvailableReportRow();
		row.setId(UUID.fromString(rs.getString("id")));
		row.setReportName(rs.getString("reportName"));
		row.setCategory(ReportKind.valueOf(rs.getString("category")));
		row.setStartDate(rs.getObject("startDate", LocalDate.class));
		row.setEndDate(rs.getObject("endDate", LocalDate.class));
		row.setGeneratedOn(rs.getObject("generatedOn", LocalDateTime.class));
		row.setFormat(rs.getString("format"));
		row.setLocation(rs.getString("location"));
		row.setVendorId(rs.getString("vendorId"));
		return row;
	}
}