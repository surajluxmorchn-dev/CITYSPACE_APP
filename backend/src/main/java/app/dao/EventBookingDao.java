package app.dao;

import java.util.List;

import app.entity.Booking;
import app.entity.Event;
import app.entity.EventBooking;

public interface EventBookingDao {

    // VENDOR BOOKING LIST

    List<EventBooking> findAll(
            String vendorId,
            String eventId
    );

    // BOOKING RETRIEVAL

    List<EventBooking> getByUser(String userId);

    List<EventBooking> getByVendor(String vendorId);

    EventBooking getById(String bookingId);

    List<EventBooking> getByEvent(String eventId);

    List<EventBooking> getAll();

    List<EventBooking> getByStatus(String status);

    // EVENT VALIDATION

    Event findEventById(String eventId);

    // TICKET CATEGORY CAPACITY

    boolean existsTicketCategory(
            String ticketCategoryId,
            String eventId
    );

    boolean reserveTicketCategoryCapacity(
            String ticketCategoryId,
            String eventId,
            int tickets
    );

    void releaseTicketCategoryCapacity(
            String ticketCategoryId,
            String eventId,
            int tickets
    );

    // EVENT SLOT CAPACITY

    boolean existsEventSlot(
            String slotId,
            String eventId
    );

    boolean reserveSlotCapacity(
            String slotId,
            String eventId,
            int tickets
    );

    void releaseSlotCapacity(
            String slotId,
            String eventId,
            int tickets
    );

    // CREATE AND CANCEL BOOKING

    String create(EventBooking booking);

    String cancel(String bookingId);

    String saveBooking(Booking booking);
}