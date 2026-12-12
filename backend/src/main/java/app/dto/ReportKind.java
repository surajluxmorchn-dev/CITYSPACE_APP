package app.dto;

import java.util.Locale;

public enum ReportKind {
	VENDOR, SALES, REVENUE, BOOKING, USER, ALL;

	public static ReportKind parse(String value) {
		if (value == null || value.isBlank())
			return ALL;
		try {
			return valueOf(value.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("reportCategory must be VENDOR, SALES, REVENUE, BOOKING, USER or ALL");
		}
	}
}