package app.service;

import java.util.List;

import app.dto.EventBookingDto;
import app.dto.EventBookingRequestDto;
import app.dto.EventBookingResponseDto;
import app.entity.EventBooking;

public interface EventBookingService {

    // VENDOR EVENT BOOKINGS

    List<EventBookingDto> list(
            String vendorId,
            String eventId
    );

    // USER EVENT BOOKINGS

    List<EventBooking> getByUser(String userId);

    List<EventBooking> getByVendor(String vendorId);

    List<EventBooking> getByEvent(String eventId);

    List<EventBooking> getAll();

    List<EventBooking> getByStatus(String status);

    EventBooking getById(String bookingId);

    // CREATE AND CANCEL BOOKINGS

    EventBooking create(EventBooking booking);

    String cancel(String bookingId);

    // BOOKING WITH ATTENDEE DETAILS

    EventBookingResponseDto createBooking(
            String userId,
            EventBookingRequestDto requestDto
    );
}