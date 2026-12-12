package app.dto;

import java.util.List;

public class BookingCategoryBreakdown {
    private long totalBookings;
    private List<BookingCategoryRow> categories = List.of();

    public long getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(long totalBookings) {
        this.totalBookings = totalBookings;
    }

    public List<BookingCategoryRow> getCategories() {
        return categories;
    }

    public void setCategories(List<BookingCategoryRow> categories) {
        this.categories = categories;
    }
}