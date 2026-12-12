package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
public class AdminBookingRowResponse {

    private String bookingId;
    private String module;
    private String bookingType;
    private String userId;
    private String userName;
    private String subjectName;
    private String subjectDescription;
    private LocalDateTime bookedAt;
    private LocalDate bookingDate;
    private LocalTime bookingTime;
    private BigDecimal amount;
    private String bookingStatus;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pendingReason;
}