package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class AdminBookingComparisonResponse {

    private LocalDate previousStartDate;
    private LocalDate previousEndDate;
    private BigDecimal confirmedChangePercent;
    private BigDecimal totalBookingsChangePercent;
    private BigDecimal revenueChangePercent;
}