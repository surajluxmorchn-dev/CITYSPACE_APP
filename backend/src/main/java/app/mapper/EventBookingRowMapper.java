package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.time.LocalDateTime;

import java.math.BigDecimal;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.EventBooking;

@Component
public class EventBookingRowMapper
        implements RowMapper<EventBooking> {

    @Override
    public EventBooking mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        EventBooking booking = new EventBooking();

        Set<String> columns = getColumns(rs);

        // ==========================================
        // BOOKING DETAILS
        // ==========================================

        booking.setBookingId(
                getString(rs, columns, "booking_id"));

        booking.setUserId(
                getString(rs, columns, "user_id"));

        booking.setVendorId(
                getString(rs, columns, "vendor_id"));

        booking.setEventId(
                getString(rs, columns, "event_id"));

        booking.setBookingDate(
                getString(rs, columns, "booking_date"));

        booking.setSlotId(
                getString(rs, columns, "slot_id"));

        booking.setSlotTime(
                getString(rs, columns, "slot_time"));

        // ==========================================
        // TICKET DETAILS
        // ==========================================

        booking.setTicketCategoryId(
                getString(rs, columns, "ticket_category_id"));

        booking.setTicketTier(
                getString(rs, columns, "ticket_tier"));

        booking.setNumberOfTickets(
                getInteger(rs, columns, "number_of_tickets"));

        booking.setTicketPrice(
                getDecimal(rs, columns, "ticket_price"));

        booking.setAmount(
                getDecimal(rs, columns, "amount"));

        // ==========================================
        // BOOKING STATUS
        // ==========================================

        booking.setStatus(
                getString(rs, columns, "status"));

        // ==========================================
        // CUSTOMER AND ATTENDEE DETAILS
        // ==========================================

        String customerName =
                getString(rs, columns, "customer_name");

        String attendeeName =
                getString(rs, columns, "attendee_name");

        booking.setCustomerName(
                firstNonBlank(customerName, attendeeName));

        booking.setAttendeeName(
                firstNonBlank(attendeeName, customerName));

        booking.setAttendeeEmail(
                getString(rs, columns, "attendee_email"));

        booking.setAttendeePhone(
                getString(rs, columns, "attendee_phone"));

        booking.setSpecialRequests(
                getString(rs, columns, "special_requests"));

        // ==========================================
        // PROMO CODE
        // ==========================================

        booking.setPromoCode(
                getString(rs, columns, "promo_code"));

        // ==========================================
        // PAYMENT DETAILS
        // ==========================================

        booking.setPaymentMethod(
                getString(rs, columns, "payment_method"));

        booking.setPaymentApp(
                getString(rs, columns, "payment_app"));

        booking.setUpiId(
                getString(rs, columns, "upi_id"));

        booking.setPaymentStatus(
                getString(rs, columns, "payment_status"));

        // ==========================================
        // RAZORPAY DETAILS
        // ==========================================

        booking.setRazorpayOrderId(
                getString(rs, columns, "razorpay_order_id"));

        booking.setRazorpayPaymentId(
                getString(rs, columns, "razorpay_payment_id"));

        // ==========================================
        // EVENT DETAILS
        // ==========================================

        booking.setEventName(
                getString(rs, columns, "event_name"));

        booking.setCategoryName(
                getString(rs, columns, "category_name"));

        booking.setEventLocation(
                getString(rs, columns, "event_location"));

        booking.setEventImages(
                getString(rs, columns, "event_images"));

        booking.setEventDate(
                getString(rs, columns, "event_date"));

        // ==========================================
        // AUDIT DETAILS
        // ==========================================

        booking.setCreatedAt(
                getDateTime(rs, columns, "created_at"));

        booking.setUpdatedAt(
                getDateTime(rs, columns, "updated_at"));

        return booking;
    }

    // ==========================================
    // GET AVAILABLE RESULTSET COLUMNS
    // ==========================================

    private static Set<String> getColumns(ResultSet rs)
            throws SQLException {

        ResultSetMetaData metadata = rs.getMetaData();

        Set<String> columns = new HashSet<>();

        int columnCount = metadata.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {

            columns.add(
                    metadata.getColumnLabel(i)
                            .toLowerCase(Locale.ROOT)
            );
        }

        return columns;
    }

    // ==========================================
    // CHECK COLUMN EXISTS
    // ==========================================

    private static boolean hasColumn(
            Set<String> columns,
            String columnName) {

        return columns.contains(
                columnName.toLowerCase(Locale.ROOT)
        );
    }

    // ==========================================
    // GET STRING VALUE
    // ==========================================

    private static String getString(
            ResultSet rs,
            Set<String> columns,
            String columnName) throws SQLException {

        return hasColumn(columns, columnName)
                ? rs.getString(columnName)
                : null;
    }

    // ==========================================
    // GET INTEGER VALUE
    // ==========================================

    private static Integer getInteger(
            ResultSet rs,
            Set<String> columns,
            String columnName) throws SQLException {

        return hasColumn(columns, columnName)
                ? rs.getObject(columnName, Integer.class)
                : null;
    }

    // ==========================================
    // GET BIGDECIMAL VALUE
    // ==========================================

    private static BigDecimal getDecimal(
            ResultSet rs,
            Set<String> columns,
            String columnName) throws SQLException {

        return hasColumn(columns, columnName)
                ? rs.getBigDecimal(columnName)
                : null;
    }

    // ==========================================
    // GET LOCALDATETIME VALUE
    // ==========================================

    private static LocalDateTime getDateTime(
            ResultSet rs,
            Set<String> columns,
            String columnName) throws SQLException {

        if (!hasColumn(columns, columnName)) {
            return null;
        }

        Timestamp timestamp = rs.getTimestamp(columnName);

        return timestamp != null
                ? timestamp.toLocalDateTime()
                : null;
    }

    // ==========================================
    // GET FIRST NON-BLANK VALUE
    // ==========================================

    private static String firstNonBlank(String... values) {

        for (String value : values) {

            if (value != null && !value.isBlank()) {

                return value.trim();
            }
        }

        return null;
    }
}
