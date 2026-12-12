package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class AdminBookingDetailsResponse {

    private AdminBookingDetailResponse booking;
    private List<AdminBookingPaymentResponse> payments;
}