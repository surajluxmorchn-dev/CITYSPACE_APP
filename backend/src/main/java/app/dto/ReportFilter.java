package app.dto;

import java.time.LocalDate;

public class ReportFilter {
	@org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
	public LocalDate startDate;
	@org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
	public LocalDate endDate;
	public String location;
	public String vendorId;
	public String reportCategory;

	public void setStartDate(LocalDate v) {
		startDate = v;
	}

	public void setEndDate(LocalDate v) {
		endDate = v;
	}

	public void setLocation(String v) {
		location = clean(v);
	}

	public void setVendorId(String v) {
		vendorId = clean(v);
	}

	public void setReportCategory(String v) {
		reportCategory = clean(v);
	}

	private static String clean(String s) {
		return s == null || s.isBlank() ? null : s.trim();
	}

	public ReportFilter dates(LocalDate start, LocalDate end) {
		ReportFilter f = new ReportFilter();
		f.startDate = start;
		f.endDate = end;
		f.location = location;
		f.vendorId = vendorId;
		f.reportCategory = reportCategory;
		return f;
	}

	public void validate() {
		if (startDate != null && endDate != null && startDate.isAfter(endDate))
			throw new IllegalArgumentException("startDate must be on or before endDate");
		if ((startDate != null && startDate.getYear() < 1000) || (endDate != null && endDate.getYear() > 9998))
			throw new IllegalArgumentException("Date outside supported database range");
	}
}