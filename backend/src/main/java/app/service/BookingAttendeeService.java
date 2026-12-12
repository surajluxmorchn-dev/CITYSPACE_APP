
package app.service;

import app.dto.BookingAttendeeRequestDto;
import app.dto.BookingAttendeeResponseDto;

public interface BookingAttendeeService {

	BookingAttendeeResponseDto saveAttendee(
	        String bookingId,
	        BookingAttendeeRequestDto requestDto);

}
