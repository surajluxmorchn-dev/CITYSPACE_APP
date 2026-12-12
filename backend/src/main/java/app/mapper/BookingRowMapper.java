package app.mapper;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.time.LocalDateTime;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Booking;

@Component
public class BookingRowMapper implements RowMapper<Booking> {

    @Override
    public Booking mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Booking booking = new Booking();

        Set<String> columns = getColumns(rs);

        // ==========================================
        // BOOKING DETAILS
        // ==========================================

        booking.setBookingId(
                getString(rs, columns, "booking_id"));

        booking.setUserId(
                getString(rs, columns, "user_id"));

        booking.setId(
                getString(rs, columns, "id"));

        booking.setVendorId(
                getString(rs, columns, "vendor_id"));

        booking.setBookingDate(
                getString(rs, columns, "booking_date"));

        booking.setSlotId(
                getString(rs, columns, "slot_id"));

        booking.setTicketCategoryId(
                getString(rs, columns, "ticket_category_id"));

        booking.setNumberOfGuests(
                hasColumn(columns, "number_of_guests")
                        ? rs.getInt("number_of_guests")
                        : 0);

        booking.setBookingStatus(
                getString(rs, columns, "booking_status"));

        // ==========================================
        // BOOKING AMOUNT
        // ==========================================

        if (hasColumn(columns, "total_amount")) {

            booking.setTotalAmount(
                    rs.getBigDecimal("total_amount"));
        }

        // ==========================================
        // ATTENDEE DETAILS
        // ==========================================

        booking.setAttendeeName(
                firstNonBlank(
                        getString(rs, columns, "attendee_name"),
                        getString(rs, columns, "customer_name")
                ));

        booking.setAttendeeEmail(
                firstNonBlank(
                        getString(rs, columns, "attendee_email"),
                        getString(rs, columns, "customer_email")
                ));

        booking.setAttendeePhone(
                firstNonBlank(
                        getString(rs, columns, "attendee_phone"),
                        getString(rs, columns, "customer_phone")
                ));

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

        // ==========================================
        // AUDIT DETAILS
        // ==========================================

        booking.setCreatedAt(
                getDateTime(rs, columns, "created_at"));

        booking.setCreatedBy(
                getString(rs, columns, "created_by"));

        booking.setUpdatedAt(
                getDateTime(rs, columns, "updated_at"));

        booking.setUpdatedBy(
                getString(rs, columns, "updated_by"));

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
    // CHECK WHETHER COLUMN EXISTS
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