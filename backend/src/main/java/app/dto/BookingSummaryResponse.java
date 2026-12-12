package app.dto;

import lombok.Data;

@Data
public class BookingSummaryResponse {

    private Long totalBookings;
    private Long completedBookings;
    private Long pendingBookings;
    private Long cancelledBookings;
}