package app.dao;

import app.dto.BookingCategoryBreakdown;
import app.dto.BookingStatusRow;
import java.util.List;

/** The two chart series calculated from one grouped query. */
public final class CategoryCharts {
	private final BookingCategoryBreakdown breakdown;
	private final List<BookingStatusRow> statuses;

	public CategoryCharts(BookingCategoryBreakdown breakdown, List<BookingStatusRow> statuses) {
		this.breakdown = breakdown;
		this.statuses = List.copyOf(statuses);
	}

	public BookingCategoryBreakdown getBreakdown() {
		return breakdown;
	}

	public List<BookingStatusRow> getStatuses() {
		return statuses;
	}
}