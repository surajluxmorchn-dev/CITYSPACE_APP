package app.util;

public final class BookingFilters {

    private BookingFilters() {
    }

    public enum Module {
        ALL, EVENTS, TICKETS, VENDOR, SERVICE
    }

    public enum Status {
        ALL, PENDING, CONFIRMED, CANCELLED, COMPLETED
    }

    public enum SortBy {
        bookingDate, amount
    }

    public enum Direction {
        ASC, DESC
    }
}