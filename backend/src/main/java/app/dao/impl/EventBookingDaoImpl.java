package app.dao.impl;

import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Comparator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import app.dao.EventBookingDao;

import app.entity.Booking;
import app.entity.Event;
import app.entity.EventBooking;

import app.mapper.EventBookingRowMapper;
import app.mapper.EventDashboardRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventBookingDaoImpl implements EventBookingDao {

    private final JdbcTemplate jdbcTemplate;

    private final EventBookingRowMapper eventBookingRowMapper;

    private final EventDashboardRowMapper eventDashboardRowMapper;

    // ==========================================
    // BOOKING SQL QUERIES
    // ==========================================

    @Value("${events.individual.event.booking.list}")
    private String eventBookingListQuery;

    @Value("${events.individual.event.common.booking.list}")
    private String commonEventBookingListQuery;

    @Value("${booking.getBookingsByUser}")
    private String getByUserQuery;

    @Value("${booking.getBookingsByVendor}")
    private String getByVendorQuery;

    @Value("${booking.getBookingById}")
    private String getByIdQuery;

    @Value("${booking.getBookingsByEvent}")
    private String getByEventQuery;

    @Value("${booking.getAllBookings}")
    private String getAllQuery;

    @Value("${booking.create}")
    private String createQuery;

    @Value("${booking.cancel}")
    private String cancelQuery;

    @Value("${booking.getByStatus}")
    private String getByStatusQuery;

    // ==========================================
    // EVENT SQL QUERIES
    // ==========================================

    @Value("${event.booking.findEventById}")
    private String findEventByIdQuery;

    // ==========================================
    // TICKET CATEGORY SQL QUERIES
    // ==========================================

    @Value("${event.booking.ticketCategory.exists}")
    private String existsTicketCategoryQuery;

    @Value("${event.booking.ticketCategory.reserve}")
    private String reserveTicketCategoryQuery;

    @Value("${event.booking.ticketCategory.release}")
    private String releaseTicketCategoryQuery;

    // ==========================================
    // SLOT SQL QUERIES
    // ==========================================

    @Value("${event.booking.slot.exists}")
    private String existsEventSlotQuery;

    @Value("${event.booking.slot.reserve}")
    private String reserveSlotQuery;

    @Value("${event.booking.slot.release}")
    private String releaseSlotQuery;

    // ==========================================
    // VENDOR EVENT BOOKINGS
    // ==========================================

    @Override
    public List<EventBooking> findAll(
            String vendorId,
            String eventId) {

        List<EventBooking> commonBookings = jdbcTemplate.query(
                commonEventBookingListQuery,
                eventDashboardRowMapper.eventBookingMapper(),
                vendorId,
                vendorId,
                eventId,
                eventId
        );

        List<EventBooking> legacyBookings = jdbcTemplate.query(
                eventBookingListQuery,
                eventDashboardRowMapper.eventBookingMapper(),
                vendorId,
                vendorId,
                eventId,
                eventId
        );

        Map<String, EventBooking> bookingsById = new LinkedHashMap<>();
        commonBookings.forEach(booking ->
                bookingsById.put(booking.getBookingId(), booking));
        legacyBookings.forEach(booking ->
                bookingsById.putIfAbsent(booking.getBookingId(), booking));

        return bookingsById.values().stream()
                .sorted(Comparator.comparing(
                        EventBooking::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // ==========================================
    // GET BOOKINGS BY USER
    // ==========================================

    @Override
    public List<EventBooking> getByUser(String userId) {

        return jdbcTemplate.query(
                getByUserQuery,
                eventBookingRowMapper,
                userId
        );
    }

    // ==========================================
    // GET BOOKINGS BY VENDOR
    // ==========================================

    @Override
    public List<EventBooking> getByVendor(String vendorId) {

        return jdbcTemplate.query(
                getByVendorQuery,
                eventBookingRowMapper,
                vendorId
        );
    }

    // ==========================================
    // GET BOOKING BY ID
    // ==========================================

    @Override
    public EventBooking getById(String bookingId) {

        List<EventBooking> bookings =
                jdbcTemplate.query(
                        getByIdQuery,
                        eventBookingRowMapper,
                        bookingId
                );

        return bookings.isEmpty()
                ? null
                : bookings.get(0);
    }

    // ==========================================
    // GET BOOKINGS BY EVENT
    // ==========================================

    @Override
    public List<EventBooking> getByEvent(String eventId) {

        return jdbcTemplate.query(
                getByEventQuery,
                eventBookingRowMapper,
                eventId
        );
    }

    // ==========================================
    // GET ALL BOOKINGS
    // ==========================================

    @Override
    public List<EventBooking> getAll() {

        return jdbcTemplate.query(
                getAllQuery,
                eventBookingRowMapper
        );
    }

    // ==========================================
    // GET BOOKINGS BY STATUS
    // ==========================================

    @Override
    public List<EventBooking> getByStatus(String status) {

        return jdbcTemplate.query(
                getByStatusQuery,
                eventBookingRowMapper,
                status
        );
    }

    // ==========================================
    // EVENT MAPPER
    // ==========================================

    private final RowMapper<Event> eventMapper =
            (rs, rowNum) -> {

                Event event = new Event();

                event.setId(
                        rs.getString("id"));

                event.setVendorId(
                        rs.getString("vendor_id"));

                event.setEventName(
                        rs.getString("event_name"));

                event.setEventDate(
                        rs.getString("event_date"));

                event.setEventLocation(
                        rs.getString("event_location"));

                event.setEventStatus(
                        rs.getString("event_status"));

                event.setEventPrice(
                        rs.getBigDecimal("event_price"));

                event.setCategoryName(
                        rs.getString("category_name"));

                return event;
            };

    // ==========================================
    // FIND EVENT BY ID
    // ==========================================

    @Override
    public Event findEventById(String eventId) {

        List<Event> events = jdbcTemplate.query(
                findEventByIdQuery,
                eventMapper,
                eventId
        );

        return events.isEmpty()
                ? null
                : events.get(0);
    }

    // ==========================================
    // CHECK TICKET CATEGORY
    // ==========================================

    @Override
    public boolean existsTicketCategory(
            String ticketCategoryId,
            String eventId) {

        Integer count = jdbcTemplate.queryForObject(
                existsTicketCategoryQuery,
                Integer.class,
                ticketCategoryId,
                eventId
        );

        return count != null && count > 0;
    }

    // ==========================================
    // RESERVE TICKET CATEGORY CAPACITY
    // ==========================================

    @Override
    @Transactional
    public boolean reserveTicketCategoryCapacity(
            String ticketCategoryId,
            String eventId,
            int tickets) {

        validateTicketCount(tickets);

        return jdbcTemplate.update(
                reserveTicketCategoryQuery,
                tickets,
                ticketCategoryId,
                eventId,
                tickets
        ) > 0;
    }

    // ==========================================
    // RELEASE TICKET CATEGORY CAPACITY
    // ==========================================

    @Override
    @Transactional
    public void releaseTicketCategoryCapacity(
            String ticketCategoryId,
            String eventId,
            int tickets) {

        validateTicketCount(tickets);

        int updated = jdbcTemplate.update(
                releaseTicketCategoryQuery,
                tickets,
                ticketCategoryId,
                eventId
        );

        if (updated != 1) {

            throw new IllegalStateException(
                    "Unable to release ticket category capacity"
            );
        }
    }

    // ==========================================
    // CHECK EVENT SLOT
    // ==========================================

    @Override
    public boolean existsEventSlot(
            String slotId,
            String eventId) {

        Integer count = jdbcTemplate.queryForObject(
                existsEventSlotQuery,
                Integer.class,
                slotId,
                eventId
        );

        return count != null && count > 0;
    }

    // ==========================================
    // RESERVE SLOT CAPACITY
    // ==========================================

    @Override
    @Transactional
    public boolean reserveSlotCapacity(
            String slotId,
            String eventId,
            int tickets) {

        validateTicketCount(tickets);

        return jdbcTemplate.update(
                reserveSlotQuery,
                tickets,
                slotId,
                eventId,
                tickets
        ) > 0;
    }

    // ==========================================
    // RELEASE SLOT CAPACITY
    // ==========================================

    @Override
    @Transactional
    public void releaseSlotCapacity(
            String slotId,
            String eventId,
            int tickets) {

        validateTicketCount(tickets);

        int updated = jdbcTemplate.update(
                releaseSlotQuery,
                tickets,
                slotId,
                eventId
        );

        if (updated != 1) {

            throw new IllegalStateException(
                    "Unable to release event slot capacity"
            );
        }
    }

    // ==========================================
    // CREATE EVENT BOOKING
    // ==========================================

    @Override
    @Transactional
    public String create(EventBooking booking) {

        if (booking == null) {

            throw new IllegalArgumentException(
                    "Booking details are required"
            );
        }

        validateTicketCount(
                booking.getNumberOfTickets()
        );

        String bookingId = booking.getBookingId();

        if (!StringUtils.hasText(bookingId)) {

            bookingId = generateBookingId();
        }

        String slotId = normalize(
                booking.getSlotId()
        );

        String ticketCategoryId = normalize(
                booking.getTicketCategoryId()
        );

        int updated = jdbcTemplate.update(
                createQuery,

                bookingId,
                booking.getUserId(),
                booking.getEventId(),
                booking.getVendorId(),
                booking.getBookingDate(),
                slotId,
                ticketCategoryId,
                booking.getNumberOfTickets(),
                booking.getStatus(),
                booking.getAmount(),
                booking.getAttendeeName(),
                booking.getAttendeeEmail(),
                booking.getAttendeePhone(),
                booking.getSpecialRequests(),
                booking.getPromoCode(),
                booking.getPaymentMethod(),
                booking.getPaymentApp(),
                booking.getUpiId(),
                booking.getUserId(),
                booking.getUserId()
        );

        if (updated != 1) {

            throw new IllegalStateException(
                    "Failed to create event booking"
            );
        }

        booking.setBookingId(bookingId);

        return bookingId;
    }

    // ==========================================
    // CANCEL BOOKING
    // ==========================================

    @Override
    @Transactional
    public String cancel(String bookingId) {

        if (!StringUtils.hasText(bookingId)) {

            throw new IllegalArgumentException(
                    "Booking ID is required"
            );
        }

        int updated = jdbcTemplate.update(
                cancelQuery,
                "CANCELLED",
                bookingId
        );

        if (updated != 1) {

            throw new IllegalStateException(
                    "Booking not found or cannot be cancelled"
            );
        }

        return bookingId;
    }

    // ==========================================
    // SAVE COMMON BOOKING ENTITY
    // ==========================================

    @Override
    @Transactional
    public String saveBooking(Booking booking) {

        if (booking == null) {

            throw new IllegalArgumentException(
                    "Booking details are required"
            );
        }

        EventBooking eventBooking = new EventBooking();

        eventBooking.setBookingId(
                booking.getBookingId());

        eventBooking.setUserId(
                booking.getUserId());

        eventBooking.setEventId(
                booking.getId());

        eventBooking.setVendorId(
                booking.getVendorId());

        eventBooking.setBookingDate(
                booking.getBookingDate());

        eventBooking.setSlotId(
                booking.getSlotId());

        eventBooking.setTicketCategoryId(
                booking.getTicketCategoryId());

        eventBooking.setNumberOfTickets(
                booking.getNumberOfGuests());

        eventBooking.setStatus(
                booking.getBookingStatus());

        eventBooking.setAmount(
                booking.getTotalAmount());

        eventBooking.setAttendeeName(
                booking.getAttendeeName());

        eventBooking.setAttendeeEmail(
                booking.getAttendeeEmail());

        eventBooking.setAttendeePhone(
                booking.getAttendeePhone());

        eventBooking.setSpecialRequests(
                booking.getSpecialRequests());

        eventBooking.setPromoCode(
                booking.getPromoCode());

        eventBooking.setPaymentMethod(
                booking.getPaymentMethod());

        eventBooking.setPaymentApp(
                booking.getPaymentApp());

        eventBooking.setUpiId(
                booking.getUpiId());

        String bookingId = create(eventBooking);

        booking.setBookingId(bookingId);

        return bookingId;
    }

    // ==========================================
    // GENERATE BOOKING ID
    // ==========================================

    private String generateBookingId() {

        return "EVTBK-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);
    }

    // ==========================================
    // VALIDATE TICKET COUNT
    // ==========================================

    private void validateTicketCount(Integer tickets) {

        if (tickets == null || tickets <= 0) {

            throw new IllegalArgumentException(
                    "Number of tickets must be greater than zero"
            );
        }
    }

    // ==========================================
    // NORMALIZE OPTIONAL STRING
    // ==========================================

    private String normalize(String value) {

        return StringUtils.hasText(value)
                ? value.trim()
                : null;
    }
}