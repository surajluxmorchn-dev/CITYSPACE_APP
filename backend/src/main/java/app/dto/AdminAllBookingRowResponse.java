package app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AdminAllBookingRowResponse extends AdminBookingRowResponse {

    private LocalDate bookingDate;
    private LocalTime bookingTime;

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalTime bookingTime) {
        this.bookingTime = bookingTime;
    }
}