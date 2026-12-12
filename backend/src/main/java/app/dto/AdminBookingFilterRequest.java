package app.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import app.util.BookingFilters.Direction;
import app.util.BookingFilters.Module;
import app.util.BookingFilters.SortBy;
import app.util.BookingFilters.Status;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminBookingFilterRequest {

    @Size(max = 200)
    private String search;

    @NotNull
    private Module module = Module.ALL;

    @NotNull
    private Status status = Status.ALL;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Min(0)
    private int page = 0;

    @Min(1)
    @Max(100)
    private int size = 20;

    @NotNull
    private SortBy sortBy = SortBy.bookingDate;

    @NotNull
    private Direction sortDirection = Direction.DESC;

    @AssertTrue(message = "endDate must be on or after startDate")
    public boolean isDateRangeValid() {
        return startDate == null
                || endDate == null
                || !endDate.isBefore(startDate);
    }
}