package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminCancelledBookingRowResponse extends AdminBookingRowResponse {

    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private BigDecimal refundAmount;
    private String refundStatus;
}