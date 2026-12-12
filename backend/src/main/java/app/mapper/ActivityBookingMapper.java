package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityBookingRequest;
import app.dto.ActivityBookingUserResponse;
import app.dto.ActivityBookingVendorResponse;
import app.entity.Booking;

@Component
public class ActivityBookingMapper
        implements RowMapper<ActivityBookingVendorResponse> {

    // ==================================================
    // RESULTSET TO VENDOR RESPONSE
    // ==================================================

    @Override
    public ActivityBookingVendorResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityBookingVendorResponse response =
                new ActivityBookingVendorResponse();

        response.setBookingId(
                getStringIfPresent(rs, "booking_id"));

        response.setCustomerName(
                getStringIfPresent(rs, "attendee_name"));

        response.setCustomerPhone(
                getStringIfPresent(rs, "attendee_phone"));

        response.setCustomerEmail(
                getStringIfPresent(rs, "attendee_email"));

        response.setActivityId(
                getStringIfPresent(rs, "id"));

        response.setActivityName(
                getStringIfPresent(rs, "activity_name"));

        response.setVenue(
                getStringIfPresent(rs, "venue"));

        response.setLocation(
                getStringIfPresent(rs, "location"));

        response.setBookingDate(
                getLocalDateIfPresent(rs, "booking_date"));

        response.setSlotDate(
                getLocalDateIfPresent(rs, "slot_date"));

        String slotTiming =
                getStringIfPresent(rs, "slot_timing");

        if (!isNonBlank(slotTiming)) {

            slotTiming = buildRange(
                    getStringIfPresent(rs, "start_time"),
                    getStringIfPresent(rs, "end_time"));
        }

        response.setSlotTiming(slotTiming);

        response.setParticipants(
                getIntegerIfPresent(rs, "number_of_guests"));

        response.setTicketTier(
                getStringIfPresent(rs, "ticket_tier"));

        if (hasColumn(rs, "total_amount")) {

            response.setAmount(
                    rs.getBigDecimal("total_amount"));
        }

        response.setPaymentMethod(
                getStringIfPresent(rs, "payment_method"));

        response.setPromoCode(
                getStringIfPresent(rs, "promo_code"));

        response.setSpecialRequests(
                getStringIfPresent(rs, "special_requests"));

        if (hasColumn(rs, "created_at")) {

            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            response.setBookedAt(
                    createdAt != null
                            ? createdAt.toLocalDateTime()
                            : null);
        }

        response.setStatus(
                getStringIfPresent(rs, "booking_status"));

        response.setBookingDetails(
                buildBookingDetails(
                        response.getActivityName(),
                        response.getParticipants(),
                        response.getTicketTier(),
                        response.getSlotTiming(),
                        response.getPaymentMethod(),
                        response.getPromoCode()
                ));

        return response;
    }

    // ==================================================
    // REQUEST DTO TO BOOKING ENTITY
    // ==================================================

    public Booking toEntity(ActivityBookingRequest request) {

        Booking booking = new Booking();

        booking.setUserId(request.getUserId());

        booking.setId(request.getActivityId());

        booking.setVendorId(request.getVendorId());

        booking.setBookingDate(request.getBookingDate());

        booking.setSlotId(request.getSlotId());

        booking.setTicketCategoryId(
                request.getTicketCategoryId());

        booking.setNumberOfGuests(
                request.getNumberOfGuests());

        booking.setAttendeeName(request.getAttendeeName());

        booking.setAttendeeEmail(request.getAttendeeEmail());

        booking.setAttendeePhone(request.getAttendeePhone());

        booking.setSpecialRequests(
                request.getSpecialRequests());

        booking.setPromoCode(request.getPromoCode());

        booking.setPaymentMethod(request.getPaymentMethod());

        booking.setPaymentApp(request.getPaymentApp());

        booking.setUpiId(request.getUpiId());

        booking.setTotalAmount(request.getTotalAmount());

        return booking;
    }

    // ==================================================
    // BOOKING ENTITY TO USER RESPONSE
    // ==================================================

    public ActivityBookingUserResponse toUserResponse(
            Booking booking) {

        ActivityBookingUserResponse response =
                new ActivityBookingUserResponse();

        response.setBookingId(booking.getBookingId());

        response.setUserId(booking.getUserId());

        response.setActivityId(booking.getId());

        response.setVendorId(booking.getVendorId());

        response.setBookingDate(booking.getBookingDate());

        response.setSlotId(booking.getSlotId());

        response.setTicketCategoryId(
                booking.getTicketCategoryId());

        response.setNumberOfGuests(
                booking.getNumberOfGuests());

        response.setBookingStatus(
                booking.getBookingStatus());

        response.setTotalAmount(booking.getTotalAmount());

        response.setAttendeeName(booking.getAttendeeName());

        response.setAttendeeEmail(booking.getAttendeeEmail());

        response.setAttendeePhone(booking.getAttendeePhone());

        response.setSpecialRequests(
                booking.getSpecialRequests());

        response.setPromoCode(booking.getPromoCode());

        response.setPaymentMethod(booking.getPaymentMethod());

        response.setPaymentApp(booking.getPaymentApp());

        response.setUpiId(booking.getUpiId());

        response.setCreatedAt(booking.getCreatedAt());

        return response;
    }

    // ==================================================
    // BOOKING ENTITY TO VENDOR RESPONSE
    // ==================================================

    public ActivityBookingVendorResponse toVendorResponse(
            Booking booking) {

        ActivityBookingVendorResponse response =
                new ActivityBookingVendorResponse();

        response.setBookingId(booking.getBookingId());

        response.setCustomerName(booking.getAttendeeName());

        response.setCustomerPhone(booking.getAttendeePhone());

        response.setCustomerEmail(booking.getAttendeeEmail());

        response.setActivityId(booking.getId());

        response.setBookingDate(
                booking.getBookingDate() != null
                        && !booking.getBookingDate().isBlank()
                        ? LocalDate.parse(booking.getBookingDate())
                        : null
        );

        response.setParticipants(
                booking.getNumberOfGuests());

        response.setAmount(booking.getTotalAmount());

        response.setPaymentMethod(booking.getPaymentMethod());

        response.setPromoCode(booking.getPromoCode());

        response.setSpecialRequests(
                booking.getSpecialRequests());

        response.setBookedAt(booking.getCreatedAt());

        response.setStatus(booking.getBookingStatus());

        return response;
    }

    // ==================================================
    // BUILD BOOKING DETAILS
    // ==================================================

    private static String buildBookingDetails(
            String activityName,
            Integer participants,
            String ticketTier,
            String slotTiming,
            String paymentMethod,
            String promoCode) {

        List<String> parts = new ArrayList<>();

        if (isNonBlank(activityName)) {

            parts.add(activityName.trim());
        }

        String ticketPart = null;

        if (participants != null && participants > 0) {

            ticketPart = participants
                    + (participants == 1
                            ? " Ticket"
                            : " Tickets");
        }

        if (isNonBlank(ticketTier)) {

            ticketPart = ticketPart != null
                    ? ticketPart + " • " + ticketTier.trim()
                    : ticketTier.trim();
        }

        if (isNonBlank(ticketPart)) {

            parts.add(ticketPart);
        }

        if (isNonBlank(slotTiming)) {

            parts.add(slotTiming);
        }

        if (isNonBlank(paymentMethod)) {

            parts.add(paymentMethod.trim());
        }

        if (isNonBlank(promoCode)) {

            parts.add("Promo: " + promoCode.trim());
        }

        return String.join(" | ", parts);
    }

    // ==================================================
    // BUILD SLOT TIME RANGE
    // ==================================================

    private static String buildRange(
            String start, String end) {

        if (isNonBlank(start) && isNonBlank(end)) {

            return start.trim() + " - " + end.trim();
        }

        if (isNonBlank(start)) {

            return start.trim();
        }

        if (isNonBlank(end)) {

            return end.trim();
        }

        return null;
    }

    // ==================================================
    // CHECK NON-BLANK VALUE
    // ==================================================

    private static boolean isNonBlank(String value) {

        return value != null && !value.trim().isEmpty();
    }

    // ==================================================
    // CHECK COLUMN AVAILABILITY
    // ==================================================

    private static boolean hasColumn(
            ResultSet rs,
            String columnName) throws SQLException {

        ResultSetMetaData meta = rs.getMetaData();

        int count = meta.getColumnCount();

        for (int i = 1; i <= count; i++) {

            if (columnName.equalsIgnoreCase(
                    meta.getColumnLabel(i))) {

                return true;
            }
        }

        return false;
    }

    // ==================================================
    // GET STRING VALUE
    // ==================================================

    private static String getStringIfPresent(
            ResultSet rs,
            String columnName) throws SQLException {

        return hasColumn(rs, columnName)
                ? rs.getString(columnName)
                : null;
    }

    // ==================================================
    // GET INTEGER VALUE
    // ==================================================

    private static Integer getIntegerIfPresent(
            ResultSet rs,
            String columnName) throws SQLException {

        if (!hasColumn(rs, columnName)) {

            return null;
        }

        Object val = rs.getObject(columnName);

        if (val == null) {

            return null;
        }

        if (val instanceof Number num) {

            return num.intValue();
        }

        try {

            return Integer.valueOf(
                    String.valueOf(val).trim());

        } catch (NumberFormatException ex) {

            return null;
        }
    }

    // ==================================================
    // GET LOCAL DATE VALUE
    // ==================================================

    private static LocalDate getLocalDateIfPresent(
            ResultSet rs,
            String columnName) throws SQLException {

        if (!hasColumn(rs, columnName)) {

            return null;
        }

        String raw = rs.getString(columnName);

        if (!isNonBlank(raw)) {

            return null;
        }

        String trimmed = raw.trim();

        if (trimmed.length() >= 10) {

            try {

                return LocalDate.parse(
                        trimmed.substring(0, 10));

            } catch (Exception ignored) {

            }
        }

        java.sql.Date sqlDate = rs.getDate(columnName);

        return sqlDate != null
                ? sqlDate.toLocalDate()
                : null;
    }
}