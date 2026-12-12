package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.BookingAttendeeDao;
import app.dao.EventBookingDao;
import app.dao.EventSettingsDao;
import app.dao.EventTicketTypeDao;

import app.dto.EventBookingDto;
import app.dto.EventBookingRequestDto;
import app.dto.EventBookingResponseDto;
import app.dto.BookingAttendeeRequestDto;
import app.dto.BookingAttendeeResponseDto;

import app.entity.Booking;
import app.entity.BookingAttendee;
import app.entity.Event;
import app.entity.EventBooking;
import app.entity.EventTicketType;

import app.service.EventBookingService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventBookingServiceImpl implements EventBookingService {

    private final EventBookingDao bookingDao;

    private final EventSettingsDao settings;

    private final EventTicketTypeDao eventTicketTypeDao;

    private final BookingAttendeeDao bookingAttendeeDao;

    // ==========================================
    // DATE FORMATTERS
    // ==========================================

    private static final List<DateTimeFormatter>
            FULL_DATE_FORMATTERS = List.of(

            DateTimeFormatter.ISO_LOCAL_DATE,

            formatter("EEE, MMM d, yyyy"),

            formatter("EEEE, MMM d, yyyy"),

            formatter("MMM d, yyyy"),

            formatter("d MMM yyyy"),

            formatter("dd-MM-yyyy"),

            formatter("dd/MM/yyyy"),

            formatter("yyyy/MM/dd")
    );

    private static final List<DateTimeFormatter>
            MONTH_DAY_FORMATTERS = List.of(

            formatter("EEE, MMM d"),

            formatter("MMM d"),

            formatter("d MMM")
    );

    // ==========================================
    // GET VENDOR EVENT BOOKINGS
    // ==========================================

    @Override
    public List<EventBookingDto> list(
            String vendorId,
            String eventId) {

        validateRequired(vendorId, "Vendor ID");

        vendor(settings, vendorId, false);

        return bookingDao.findAll(vendorId, eventId)
                .stream()
                .map(booking -> {

                    EventBookingDto dto = copy(
                            booking,
                            new EventBookingDto()
                    );

                    dto.setDetails(
                            buildBookingDetails(dto)
                    );

                    return dto;

                })
                .toList();
    }

    // ==========================================
    // BUILD BOOKING DETAILS
    // ==========================================

    private String buildBookingDetails(
            EventBookingDto dto) {

        String details = String.join(
                " · ",
                Stream.of(
                        dto.getEventName(),
                        dto.getTicketTier()
                )
                .filter(Objects::nonNull)
                .filter(value -> !value.isBlank())
                .toList()
        );

        if (dto.getNumberOfTickets() != null) {

            details += " ×" + dto.getNumberOfTickets();
        }

        return details.trim();
    }

    // ==========================================
    // GET BOOKINGS BY USER
    // ==========================================

    @Override
    public List<EventBooking> getByUser(String userId) {

        validateRequired(userId, "User ID");

        return bookingDao.getByUser(userId.trim());
    }

    // ==========================================
    // GET BOOKINGS BY VENDOR
    // ==========================================

    @Override
    public List<EventBooking> getByVendor(String vendorId) {

        validateRequired(vendorId, "Vendor ID");

        return bookingDao.getByVendor(vendorId.trim());
    }

    // ==========================================
    // GET BOOKINGS BY EVENT
    // ==========================================

    @Override
    public List<EventBooking> getByEvent(String eventId) {

        validateRequired(eventId, "Event ID");

        return bookingDao.getByEvent(eventId.trim());
    }

    // ==========================================
    // GET ALL BOOKINGS
    // ==========================================

    @Override
    public List<EventBooking> getAll() {

        return bookingDao.getAll();
    }

    // ==========================================
    // GET BOOKINGS BY STATUS
    // ==========================================

    @Override
    public List<EventBooking> getByStatus(String status) {

        validateRequired(status, "Booking status");

        return bookingDao.getByStatus(
                status.trim().toUpperCase(Locale.ROOT)
        );
    }

    // ==========================================
    // GET BOOKING BY ID
    // ==========================================

    @Override
    public EventBooking getById(String bookingId) {

        validateRequired(bookingId, "Booking ID");

        return bookingDao.getById(bookingId.trim());
    }

    // ==========================================
    // CREATE EVENT BOOKING
    // ==========================================

    @Override
    @Transactional
    public EventBooking create(EventBooking booking) {

        if (booking == null) {

            throw new IllegalArgumentException(
                    "Event booking request is required"
            );
        }

        // VALIDATE USER ID

        String userId = validateRequired(
                booking.getUserId(),
                "User ID"
        );

        booking.setUserId(userId);

        // VALIDATE EVENT ID

        String eventId = validateRequired(
                booking.getEventId(),
                "Event ID"
        );

        booking.setEventId(eventId);

        // VALIDATE TICKET COUNT

        Integer ticketCount = booking.getNumberOfTickets();

        if (ticketCount == null || ticketCount < 1) {

            throw new IllegalArgumentException(
                    "Number of tickets must be at least 1"
            );
        }

        // VALIDATE EVENT

        Event event = findValidEvent(eventId);

        booking.setVendorId(
                validateRequired(
                        event.getVendorId(),
                        "Event vendor ID"
                )
        );

        // VALIDATE BOOKING DATE

        LocalDate bookingDate = resolveBookingDate(
                booking.getBookingDate(),
                event.getEventDate()
        );

        booking.setBookingDate(
                bookingDate.toString()
        );

        // CALCULATE BOOKING AMOUNT
        // Uses event base price.

        BigDecimal ticketPrice = event.getEventPrice();

        if (ticketPrice == null
                || ticketPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalStateException(
                    "Invalid event ticket price"
            );
        }

        BigDecimal amount = ticketPrice.multiply(
                BigDecimal.valueOf(ticketCount)
        );

        booking.setTicketPrice(ticketPrice);

        booking.setAmount(amount);

        // NORMALIZE PAYMENT METHOD

        String paymentMethod = normalizePaymentMethod(
                booking.getPaymentMethod()
        );

        booking.setPaymentMethod(paymentMethod);

        // ASSIGN BOOKING STATUS

        if ("PAY_AT_VENUE".equals(paymentMethod)
                || amount.compareTo(BigDecimal.ZERO) == 0) {

            booking.setStatus("CONFIRMED");

        } else {

            booking.setStatus("PENDING");
        }

        // VALIDATE TICKET CATEGORY

        String ticketCategoryId = trimToNull(
                booking.getTicketCategoryId()
        );

        booking.setTicketCategoryId(ticketCategoryId);

        if (ticketCategoryId != null) {

            if (!bookingDao.existsTicketCategory(
                    ticketCategoryId,
                    eventId)) {

                throw new IllegalArgumentException(
                        "Invalid ticket category for this event"
                );
            }

            boolean reserved =
                    bookingDao.reserveTicketCategoryCapacity(
                            ticketCategoryId,
                            eventId,
                            ticketCount
                    );

            if (!reserved) {

                throw new IllegalStateException(
                        "Insufficient ticket category capacity"
                );
            }
        }

        // VALIDATE EVENT SLOT

        String slotId = trimToNull(
                booking.getSlotId()
        );

        booking.setSlotId(slotId);

        if (slotId != null) {

            if (!bookingDao.existsEventSlot(
                    slotId,
                    eventId)) {

                throw new IllegalArgumentException(
                        "Invalid slot for this event"
                );
            }

            boolean reserved =
                    bookingDao.reserveSlotCapacity(
                            slotId,
                            eventId,
                            ticketCount
                    );

            if (!reserved) {

                throw new IllegalStateException(
                        "Insufficient event slot capacity"
                );
            }
        }

        // GENERATE BOOKING ID

        booking.setBookingId(
                generateBookingId("EVTBK-")
        );

        // SAVE BOOKING

        String bookingId = bookingDao.create(booking);

        EventBooking created = bookingDao.getById(bookingId);

        if (created == null) {

            throw new IllegalStateException(
                    "Unable to retrieve created booking"
            );
        }

        return created;
    }

    // ==========================================
    // CANCEL EVENT BOOKING
    // ==========================================

    @Override
    @Transactional
    public String cancel(String bookingId) {

        String normalizedId = validateRequired(
                bookingId,
                "Booking ID"
        );

        EventBooking existing =
                bookingDao.getById(normalizedId);

        if (existing == null) {

            throw new IllegalArgumentException(
                    "Booking not found: " + normalizedId
            );
        }

        // PREVENT DUPLICATE CANCELLATION

        if ("CANCELLED".equalsIgnoreCase(
                existing.getStatus())) {

            return normalizedId;
        }

        // TICKET-TYPE BOOKINGS USE DIFFERENT INVENTORY

        if (normalizedId.startsWith("EVTBK-TYPE-")) {

            throw new IllegalStateException(
                    "Ticket-type booking cancellation requires "
                    + "ticket-type inventory restoration"
            );
        }

        // VALIDATE CURRENT STATUS

        if (!"PENDING".equalsIgnoreCase(existing.getStatus())
                && !"CONFIRMED".equalsIgnoreCase(
                        existing.getStatus())) {

            throw new IllegalStateException(
                    "Booking cannot be cancelled"
            );
        }

        // VALIDATE TICKET COUNT

        Integer tickets = existing.getNumberOfTickets();

        if (tickets == null || tickets < 1) {

            throw new IllegalStateException(
                    "Invalid existing booking ticket quantity"
            );
        }

        String eventId = validateRequired(
                existing.getEventId(),
                "Event ID"
        );

        // UPDATE BOOKING STATUS

        String result = bookingDao.cancel(normalizedId);

        if (!normalizedId.equals(result)) {

            throw new IllegalStateException(
                    "Booking cancellation failed"
            );
        }

        // RELEASE TICKET CATEGORY CAPACITY

        String ticketCategoryId = trimToNull(
                existing.getTicketCategoryId()
        );

        if (ticketCategoryId != null) {

            bookingDao.releaseTicketCategoryCapacity(
                    ticketCategoryId,
                    eventId,
                    tickets
            );
        }

        // RELEASE EVENT SLOT CAPACITY

        String slotId = trimToNull(
                existing.getSlotId()
        );

        if (slotId != null) {

            bookingDao.releaseSlotCapacity(
                    slotId,
                    eventId,
                    tickets
            );
        }

        return normalizedId;
    }

    // ==========================================
    // CREATE BOOKING WITH ATTENDEE DETAILS
    // ==========================================

    @Override
    @Transactional
    public EventBookingResponseDto createBooking(
            String userId,
            EventBookingRequestDto requestDto) {

        userId = validateRequired(userId, "User ID");

        if (requestDto == null) {

            throw new IllegalArgumentException(
                    "Booking request is required"
            );
        }

        // VALIDATE BOOKING DETAILS

        if (requestDto.getEventId() == null
                || requestDto.getTicketTypeId() == null
                || requestDto.getTicketQuantity() == null
                || requestDto.getTicketQuantity() < 1
                || requestDto.getTicketQuantity() > 10) {

            throw new IllegalArgumentException(
                    "Invalid booking details"
            );
        }

        String eventId = validateRequired(
                String.valueOf(requestDto.getEventId()),
                "Event ID"
        );

        int ticketQuantity =
                requestDto.getTicketQuantity();

        // VALIDATE EVENT

        Event event = findValidEvent(eventId);

        // VALIDATE ATTENDEES

        List<BookingAttendeeRequestDto> attendees =
                requestDto.getAttendees();

        if (attendees == null
                || attendees.size() != ticketQuantity) {

            throw new IllegalArgumentException(
                    "Attendee count must match ticket quantity"
            );
        }

        for (BookingAttendeeRequestDto attendee : attendees) {

            if (attendee == null) {

                throw new IllegalArgumentException(
                        "Attendee details are required"
                );
            }

            validateRequired(
                    attendee.getFullName(),
                    "Attendee name"
            );

            validateRequired(
                    attendee.getEmail(),
                    "Attendee email"
            );

            validateRequired(
                    attendee.getPhoneNumber(),
                    "Attendee phone number"
            );
        }

        // VALIDATE TICKET TYPE

        EventTicketType ticketType =
                eventTicketTypeDao.getTicketTypeById(
                        requestDto.getTicketTypeId()
                );

        if (ticketType == null) {

            throw new IllegalArgumentException(
                    "Selected ticket type not found"
            );
        }

        if (!Objects.equals(
                String.valueOf(ticketType.getEventId()),
                eventId)) {

            throw new IllegalArgumentException(
                    "Selected ticket does not belong to this event"
            );
        }

        // CALCULATE TOTAL AMOUNT

        BigDecimal ticketPrice = ticketType.getTicketPrice();

        if (ticketPrice == null
                || ticketPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalStateException(
                    "Invalid ticket price"
            );
        }

        BigDecimal totalAmount = ticketPrice.multiply(
                BigDecimal.valueOf(ticketQuantity)
        );

        // RESERVE AVAILABLE TICKET QUANTITY

        boolean quantityReduced =
                eventTicketTypeDao.reduceAvailableQuantity(
                        requestDto.getTicketTypeId(),
                        ticketQuantity
                );

        if (!quantityReduced) {

            throw new IllegalStateException(
                    "Insufficient tickets available"
            );
        }

        // CREATE COMMON BOOKING ENTITY

        Booking booking = new Booking();

        String bookingId =
                generateBookingId("EVTBK-TYPE-");

        booking.setBookingId(bookingId);

        booking.setUserId(userId);

        booking.setId(eventId);

        booking.setVendorId(
                validateRequired(
                        event.getVendorId(),
                        "Vendor ID"
                )
        );

        booking.setNumberOfGuests(ticketQuantity);

        booking.setBookingStatus(
                totalAmount.compareTo(BigDecimal.ZERO) == 0
                        ? "CONFIRMED"
                        : "PENDING"
        );

        booking.setBookingDate(
                resolveBookingDate(
                        null,
                        event.getEventDate()
                ).toString()
        );

        booking.setTicketCategoryId(
                String.valueOf(
                        requestDto.getTicketTypeId()
                )
        );

        booking.setTotalAmount(totalAmount);

        booking.setCreatedBy(userId);

        booking.setUpdatedBy(userId);

        // PRIMARY ATTENDEE DETAILS

        BookingAttendeeRequestDto primaryAttendee =
                attendees.get(0);

        booking.setAttendeeName(
                primaryAttendee.getFullName()
        );

        booking.setAttendeeEmail(
                primaryAttendee.getEmail()
        );

        booking.setAttendeePhone(
                primaryAttendee.getPhoneNumber()
        );

        booking.setSpecialRequests(
                primaryAttendee.getSpecialRequests()
        );

        // SAVE BOOKING

        String savedBookingId =
                bookingDao.saveBooking(booking);

        if (savedBookingId == null
                || savedBookingId.isBlank()) {

            throw new IllegalStateException(
                    "Unable to save booking"
            );
        }

        // SAVE ATTENDEE DETAILS

        List<BookingAttendeeResponseDto> attendeeResponses =
                new ArrayList<>();

        for (BookingAttendeeRequestDto attendeeRequest
                : attendees) {

            BookingAttendee attendee = new BookingAttendee();

            attendee.setBookingId(savedBookingId);

            attendee.setFullName(
                    attendeeRequest.getFullName()
            );

            attendee.setEmail(
                    attendeeRequest.getEmail()
            );

            attendee.setPhoneNumber(
                    attendeeRequest.getPhoneNumber()
            );

            attendee.setSpecialRequests(
                    attendeeRequest.getSpecialRequests()
            );

            Long attendeeId =
                    bookingAttendeeDao.saveAttendee(attendee);

            if (attendeeId == null) {

                throw new IllegalStateException(
                        "Unable to save attendee details"
                );
            }

            // PREPARE ATTENDEE RESPONSE

            BookingAttendeeResponseDto attendeeResponse =
                    new BookingAttendeeResponseDto();

            attendeeResponse.setAttendeeId(attendeeId);

            attendeeResponse.setFullName(
                    attendee.getFullName()
            );

            attendeeResponse.setEmail(
                    attendee.getEmail()
            );

            attendeeResponse.setPhoneNumber(
                    attendee.getPhoneNumber()
            );

            attendeeResponse.setSpecialRequests(
                    attendee.getSpecialRequests()
            );

            attendeeResponses.add(attendeeResponse);
        }

        // PREPARE BOOKING RESPONSE

        EventBookingResponseDto response =
                new EventBookingResponseDto();

        response.setBookingId(savedBookingId);

        response.setBookingReference(savedBookingId);

        response.setUserId(userId);

        response.setEventId(requestDto.getEventId());

        response.setTicketTypeId(
                requestDto.getTicketTypeId()
        );

        response.setTicketQuantity(ticketQuantity);

        response.setBookingStatus(
                booking.getBookingStatus()
        );

        response.setAttendees(attendeeResponses);

        return response;
    }

    // ==========================================
    // FIND AND VALIDATE EVENT
    // ==========================================

    private Event findValidEvent(String eventId) {

        Event event = bookingDao.findEventById(eventId);

        if (event == null) {

            throw new IllegalArgumentException(
                    "Event not found: " + eventId
            );
        }

        String status = trimToNull(event.getEventStatus());

        if (status == null
                || List.of(
                        "DELETED",
                        "CANCELLED",
                        "INACTIVE",
                        "COMPLETED",
                        "EXPIRED"
                ).contains(status.toUpperCase(Locale.ROOT))) {

            throw new IllegalStateException(
                    "This event is not available for booking"
            );
        }

        return event;
    }

    // ==========================================
    // NORMALIZE PAYMENT METHOD
    // ==========================================

    private static String normalizePaymentMethod(
            String rawMethod) {

        if (rawMethod == null || rawMethod.isBlank()) {

            return "UPI";
        }

        String upper = rawMethod.trim()
                .toUpperCase(Locale.ROOT);

        if ("COD".equals(upper)
                || upper.contains("VENUE")) {

            return "PAY_AT_VENUE";
        }

        if (upper.contains("CARD")) {

            return "CARD";
        }

        if (upper.contains("NET")) {

            return "NETBANKING";
        }

        if (upper.contains("UPI")
                || upper.contains("GPAY")
                || upper.contains("PHONEPE")
                || upper.contains("PAYTM")) {

            return "UPI";
        }

        if (upper.contains("RAZORPAY")) {

            return "RAZORPAY";
        }

        throw new IllegalArgumentException(
                "Unsupported payment method"
        );
    }

    // ==========================================
    // RESOLVE BOOKING DATE
    // ==========================================

    private static LocalDate resolveBookingDate(
            String requestedDate,
            String eventDate) {

        LocalDate parsedEventDate =
                tryParseDate(eventDate);

        if (parsedEventDate == null) {

            throw new IllegalStateException(
                    "Invalid event date"
            );
        }

        LocalDate selectedDate = parsedEventDate;

        if (trimToNull(requestedDate) != null) {

            selectedDate = tryParseDate(requestedDate);

            if (selectedDate == null) {

                throw new IllegalArgumentException(
                        "Invalid booking date"
                );
            }
        }

        if (selectedDate.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Booking date cannot be in the past"
            );
        }

        if (!selectedDate.equals(parsedEventDate)) {

            throw new IllegalArgumentException(
                    "Booking date must match the event date"
            );
        }

        return selectedDate;
    }

    // ==========================================
    // PARSE DATE
    // ==========================================

    private static LocalDate tryParseDate(String rawDate) {

        String text = trimToNull(rawDate);

        if (text == null) {

            return null;
        }

        if ("today".equalsIgnoreCase(text)) {

            return LocalDate.now();
        }

        if ("tomorrow".equalsIgnoreCase(text)) {

            return LocalDate.now().plusDays(1);
        }

        if (text.length() >= 10
                && text.substring(0, 10)
                       .matches("\\d{4}-\\d{2}-\\d{2}")) {

            try {

                return LocalDate.parse(
                        text.substring(0, 10)
                );

            } catch (DateTimeParseException ignored) {
                // Try other formats.
            }
        }

        String datePart = text
                .split("\\|")[0]
                .split("•")[0]
                .trim();

        for (DateTimeFormatter formatter
                : FULL_DATE_FORMATTERS) {

            try {

                return LocalDate.parse(datePart, formatter);

            } catch (DateTimeParseException ignored) {
                // Try next format.
            }
        }

        int currentYear = LocalDate.now().getYear();

        for (DateTimeFormatter formatter
                : MONTH_DAY_FORMATTERS) {

            try {

                MonthDay monthDay =
                        MonthDay.parse(datePart, formatter);

                return monthDay.atYear(currentYear);

            } catch (DateTimeParseException ignored) {
                // Try next format.
            }
        }

        return null;
    }

    // ==========================================
    // DATE FORMATTER
    // ==========================================

    private static DateTimeFormatter formatter(
            String pattern) {

        return new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern(pattern)
                .toFormatter(Locale.ENGLISH);
    }

    // ==========================================
    // GENERATE BOOKING ID
    // ==========================================

    private static String generateBookingId(String prefix) {

        return prefix + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);
    }

    // ==========================================
    // REQUIRED FIELD VALIDATION
    // ==========================================

    private static String validateRequired(
            String value,
            String fieldName) {

        String normalized = trimToNull(value);

        if (normalized == null) {

            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }

        return normalized;
    }

    // ==========================================
    // TRIM NULLABLE STRING
    // ==========================================

    private static String trimToNull(String value) {

        if (value == null || value.isBlank()) {

            return null;
        }

        return value.trim();
    }
}