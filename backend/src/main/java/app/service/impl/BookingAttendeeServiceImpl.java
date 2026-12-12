
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.BookingAttendeeDao;
import app.dto.BookingAttendeeRequestDto;
import app.dto.BookingAttendeeResponseDto;
import app.entity.BookingAttendee;
import app.service.BookingAttendeeService;

@Service
public class BookingAttendeeServiceImpl implements BookingAttendeeService {

    private final BookingAttendeeDao bookingAttendeeDao;

    public BookingAttendeeServiceImpl(BookingAttendeeDao bookingAttendeeDao) {
        this.bookingAttendeeDao = bookingAttendeeDao;
    }

    @Override
    public BookingAttendeeResponseDto saveAttendee(
            String bookingId,
            BookingAttendeeRequestDto requestDto) {

        BookingAttendee attendee = new BookingAttendee();

        attendee.setBookingId(bookingId);
        attendee.setFullName(requestDto.getFullName());
        attendee.setEmail(requestDto.getEmail());
        attendee.setPhoneNumber(requestDto.getPhoneNumber());
        attendee.setSpecialRequests(requestDto.getSpecialRequests());

        Long attendeeId = bookingAttendeeDao.saveAttendee(attendee);

        BookingAttendeeResponseDto responseDto =
                new BookingAttendeeResponseDto();

        responseDto.setAttendeeId(attendeeId);
        responseDto.setFullName(attendee.getFullName());
        responseDto.setEmail(attendee.getEmail());
        responseDto.setPhoneNumber(attendee.getPhoneNumber());
        responseDto.setSpecialRequests(attendee.getSpecialRequests());

        return responseDto;
    }
}
