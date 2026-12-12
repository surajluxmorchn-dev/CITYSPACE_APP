
package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import app.dao.PlayBookingDao;
import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;
import app.dto.PlayBookingRequest;
import app.dto.PlayBookingResponse;
import app.service.PlayBookingService;

@Service
public class PlayBookingServiceImpl
        implements PlayBookingService {

    private final PlayBookingDao playBookingDao;

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern SLOT_START_TIME_PATTERN =
        Pattern.compile("(\\d{1,2}):(\\d{2})(?::\\d{2})?\\s*(AM|PM)?", Pattern.CASE_INSENSITIVE);
    private static final ZoneId BOOKING_ZONE = ZoneId.of("Asia/Kolkata");

    public PlayBookingServiceImpl(PlayBookingDao playBookingDao) {
        this.playBookingDao = playBookingDao;
    }

    @Override
    public List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Booking list request is required");
        }
        validateRequired(request.getVendorId(), "Vendor ID");
        if (request.getDate() == null) {
            request.setDate(LocalDate.now());
        }

        return playBookingDao.getBookings(request);
    }
 @Override
    public PlayBookingResponse createBooking(PlayBookingRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Booking request is required");
        }

        validateRequired(request.getVendorId(), "Vendor ID");
        validateRequired(request.getUserId(), "User ID");
        validateRequired(request.getCustomerName(), "Customer name");
        validateRequired(request.getMobileNumber(), "Mobile number");
        validateRequired(request.getEmail(), "Email");
        validateRequired(request.getState(), "State");

        if (!EMAIL_PATTERN.matcher(request.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (!request.getMobileNumber().trim().matches("\\d{10,15}")) {
            throw new IllegalArgumentException("Invalid mobile number");
        }

        if (request.getBookingDate() == null) {
            throw new IllegalArgumentException("Booking date is required");
        }

        validateFutureSlot(request);

        if (request.getAmount() == null ||
            request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        String bookingId = "PLAYBK-" +
            UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        int result = playBookingDao.createBooking(bookingId, request);

        if (result <= 0) {
            throw new RuntimeException("Unable to create Play booking");
        }

        return getBookingById(bookingId);
    }

    private void validateFutureSlot(PlayBookingRequest request) {
        String timeValue = request.getBookingTime();
        if (timeValue == null || timeValue.trim().isEmpty()) {
            timeValue = request.getBookingDetails();
        }

        Matcher matcher = SLOT_START_TIME_PATTERN.matcher(timeValue == null ? "" : timeValue);
        if (!matcher.find()) {
            throw new IllegalArgumentException("A valid Play booking time is required");
        }

        int hour = Integer.parseInt(matcher.group(1));
        int minute = Integer.parseInt(matcher.group(2));
        String period = matcher.group(3);
        if (minute > 59) {
            throw new IllegalArgumentException("A valid Play booking time is required");
        }

        if (period != null) {
            if (hour < 1 || hour > 12) {
                throw new IllegalArgumentException("A valid Play booking time is required");
            }
            hour = (hour % 12) + ("PM".equalsIgnoreCase(period) ? 12 : 0);
        } else if (hour > 23) {
            throw new IllegalArgumentException("A valid Play booking time is required");
        }

        LocalDateTime slotStart = LocalDateTime.of(
            request.getBookingDate(),
            LocalTime.of(hour, minute)
        );
        if (!slotStart.isAfter(LocalDateTime.now(BOOKING_ZONE))) {
            throw new IllegalArgumentException(
                "The selected Play slot has already started. Please choose a future slot."
            );
        }
    }

    @Override
    public PlayBookingResponse getBookingById(String bookingId) {

        validateRequired(bookingId, "Booking ID");

        return playBookingDao.findByBookingId(bookingId.trim())
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Play booking not found: " + bookingId
                )
            );
    }

    @Override
    public List<PlayBookingResponse> getBookingsByUserId(String userId) {

        validateRequired(userId, "User ID");

        return playBookingDao.findByUserId(userId.trim());
    }

    @Override
    public PlayBookingResponse cancelBooking(String bookingId) {

        validateRequired(bookingId, "Booking ID");

        PlayBookingResponse booking = getBookingById(bookingId);

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException(
                "Booking is already cancelled"
            );
        }

        int result = playBookingDao.cancelBooking(bookingId.trim());

        if (result <= 0) {
            throw new RuntimeException(
                "Unable to cancel Play booking"
            );
        }

        return getBookingById(bookingId);
    }

    private void validateRequired(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " is required"
            );
        }
    }

	
}
