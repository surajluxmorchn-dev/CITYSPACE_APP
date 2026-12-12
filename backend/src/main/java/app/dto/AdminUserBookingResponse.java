package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class AdminUserBookingResponse {

    private BookingSummaryResponse summary;

    private List<AdminBookingHistoryResponse> bookings;
}