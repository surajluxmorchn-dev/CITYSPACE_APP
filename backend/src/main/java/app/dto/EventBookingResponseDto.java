
package app.dto;

import java.util.List;

import lombok.Data;
@Data
public class EventBookingResponseDto {

	private String bookingId;
    private String bookingReference;
    private String userId;
    private Long eventId;
    private String ticketTypeId;
    private Integer ticketQuantity;
    private String bookingStatus;
    private List<BookingAttendeeResponseDto> attendees;

 
}
