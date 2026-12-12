
package app.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityBookingDao;
import app.dto.ActivityBookingUserResponse;
import app.dto.ActivityBookingVendorResponse;
import app.entity.Booking;
import app.exception.BookingNotAvailableException;
import app.mapper.ActivityBookingMapper;

@Repository
public class ActivityBookingDaoImpl implements ActivityBookingDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityBookingMapper activityBookingMapper;

    @Value("${activity.bookings.get.all}")
    private String getAllBookingsSql;

    @Value("${activity.bookings.get.by.activity}")
    private String getBookingsByActivityIdSql;

    @Value("${activity.bookings.get.by.vendor}")
    private String getBookingsByVendorIdSql;
	
	@Value("${activity.booking.insert}")
    private String insertBooking;

    @Value("${activity.booking.findById}")
    private String findById;

    @Value("${activity.booking.findByUserId}")
    private String findBookingsByUserId;

    @Value("${activity.booking.cancel}")
    private String cancelBookingSql;
    
    @Value("${activity.slot.get.by.id}")
    private String getSlotByIdSql;
    
    @Value("${activity.slot.exists}")
    private String slotExistsQuery;

    @Value("${activity.slot.reserve}")
    private String reserveSlotQuery;

    @Value("${activity.ticket.category.exists}")
    private String categoryExistsQuery;

    @Value("${activity.ticket.category.reserve}")
    private String reserveTicketCategoryQuery;

    public ActivityBookingDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityBookingMapper activityBookingMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityBookingMapper = activityBookingMapper;
    }

     private final RowMapper<Booking> rowMapper = new RowMapper<Booking>() {

        @Override
        public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {

            Booking booking = new Booking();

            booking.setBookingId(rs.getString("booking_id"));
            booking.setUserId(rs.getString("user_id"));
            booking.setId(rs.getString("id"));
            booking.setVendorId(rs.getString("vendor_id"));
            booking.setBookingDate(rs.getString("booking_date"));
            booking.setSlotId(rs.getString("slot_id"));
            booking.setTicketCategoryId(rs.getString("ticket_category_id"));
            booking.setNumberOfGuests(rs.getInt("number_of_guests"));
            booking.setBookingStatus(rs.getString("booking_status"));
            booking.setTotalAmount(rs.getBigDecimal("total_amount"));

            booking.setAttendeeName(rs.getString("attendee_name"));
            booking.setAttendeeEmail(rs.getString("attendee_email"));
            booking.setAttendeePhone(rs.getString("attendee_phone"));
            booking.setSpecialRequests(rs.getString("special_requests"));
            booking.setPromoCode(rs.getString("promo_code"));
            booking.setPaymentMethod(rs.getString("payment_method"));
            booking.setPaymentApp(rs.getString("payment_app"));
            booking.setUpiId(rs.getString("upi_id"));

            if (rs.getTimestamp("created_at") != null) {
                booking.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }

            booking.setCreatedBy(rs.getString("created_by"));

            if (rs.getTimestamp("updated_at") != null) {
                booking.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
                );
            }

            booking.setUpdatedBy(rs.getString("updated_by"));

            return booking;
        }
    };

    private final RowMapper<ActivityBookingVendorResponse> vendorBookingRowMapper =
            (rs, rowNum) -> {
                ActivityBookingVendorResponse response =
                        new ActivityBookingVendorResponse();
                response.setBookingId(rs.getString("booking_id"));
                response.setCustomerName(rs.getString("customer_name"));
                response.setCustomerPhone(rs.getString("customer_phone"));
                response.setCustomerEmail(rs.getString("customer_email"));
                response.setActivityId(rs.getString("activity_id"));
                response.setActivityName(rs.getString("activity_name"));
                response.setVenue(rs.getString("venue"));
                response.setLocation(rs.getString("location"));

                String bookingDate = rs.getString("booking_date");
                if (bookingDate != null && !bookingDate.isBlank()) {
                    response.setBookingDate(
                            java.time.LocalDate.parse(bookingDate));
                }

                String slotDate = rs.getString("slot_date");
                if (slotDate != null && !slotDate.isBlank()) {
                    response.setSlotDate(java.time.LocalDate.parse(slotDate));
                }

                String slotStart = rs.getString("slot_start_time");
                String slotEnd = rs.getString("slot_end_time");
                response.setSlotTiming(
                        slotStart == null ? slotEnd
                                : slotEnd == null ? slotStart
                                        : slotStart + " - " + slotEnd);
                response.setParticipants(
                        rs.getObject("participants", Integer.class));
                response.setTicketTier(rs.getString("ticket_tier"));
                response.setAmount(rs.getBigDecimal("amount"));
                response.setPaymentMethod(rs.getString("payment_method"));
                response.setPromoCode(rs.getString("promo_code"));
                response.setSpecialRequests(rs.getString("special_requests"));
                response.setStatus(rs.getString("status"));
                if (rs.getTimestamp("booked_at") != null) {
                    response.setBookedAt(
                            rs.getTimestamp("booked_at").toLocalDateTime());
                }
                return response;
            };
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int save(Booking booking) {

        int guests = booking.getNumberOfGuests() > 0
                ? booking.getNumberOfGuests()
                : 1;

        // Validate and reserve activity slot
        if (booking.getSlotId() != null && !booking.getSlotId().isBlank()) {

            Integer slotExists = jdbcTemplate.queryForObject(
                    slotExistsQuery,
                    Integer.class,
                    booking.getSlotId(),
                    booking.getId()
            );

            if (slotExists == null || slotExists == 0) {
                throw new IllegalArgumentException(
                        "Selected activity slot not found."
                );
            }

            int updatedSeats = jdbcTemplate.update(
                    reserveSlotQuery,
                    guests,
                    booking.getSlotId(),
                    booking.getId(),
                    guests
            );

            if (updatedSeats == 0) {
                throw new BookingNotAvailableException(
                        "Not enough seats available for the selected slot."
                );
            }
        }

        // Validate and reserve ticket category
        if (booking.getTicketCategoryId() != null
                && !booking.getTicketCategoryId().isBlank()) {

            Integer categoryExists = jdbcTemplate.queryForObject(
                    categoryExistsQuery,
                    Integer.class,
                    booking.getTicketCategoryId(),
                    booking.getId()
            );

            if (categoryExists == null || categoryExists == 0) {
                throw new IllegalArgumentException(
                        "Ticket category not found for the selected activity."
                );
            }

            int reservedTickets = jdbcTemplate.update(
                    reserveTicketCategoryQuery,
                    guests,
                    booking.getTicketCategoryId(),
                    booking.getId(),
                    guests
            );

            if (reservedTickets == 0) {
                throw new BookingNotAvailableException(
                        "Not enough tickets remain in the selected category."
                );
            }
        }

        // Insert booking
        return jdbcTemplate.update(
                insertBooking,
                booking.getBookingId(),
                booking.getUserId(),
                booking.getId(),
                booking.getVendorId(),
                booking.getBookingDate(),
                booking.getSlotId(),
                booking.getTicketCategoryId(),
                booking.getNumberOfGuests(),
                booking.getBookingStatus(),
                booking.getTotalAmount(),
                booking.getAttendeeName(),
                booking.getAttendeeEmail(),
                booking.getAttendeePhone(),
                booking.getSpecialRequests(),
                booking.getPromoCode(),
                booking.getPaymentMethod(),
                booking.getPaymentApp(),
                booking.getUpiId(),
                booking.getCreatedBy()
        );
    }
    @Override
    public Optional<Booking> findByBookingId(String bookingId) {

        List<Booking> result = jdbcTemplate.query(
            findById,
            rowMapper,
            bookingId
        );

        return result.stream().findFirst();
    }

    @Override
    public List<Booking> findByUserId(String userId) {

        return jdbcTemplate.query(
            findBookingsByUserId,
            rowMapper,
            userId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelBooking(String bookingId) {
        Optional<Booking> existingOpt = findByBookingId(bookingId);
        int cancelled = jdbcTemplate.update(
            cancelBookingSql,
            bookingId
        );
        if (cancelled > 0 && existingOpt.isPresent()) {
            Booking existing = existingOpt.get();
            if (existing.getSlotId() != null && !existing.getSlotId().isBlank()) {
                int guests = existing.getNumberOfGuests() > 0 ? existing.getNumberOfGuests() : 1;
                jdbcTemplate.update(
                    "UPDATE activity_slots SET available_seats = LEAST(capacity, available_seats + ?) WHERE slot_id = ?",
                    guests,
                    existing.getSlotId()
                );
            }
            if (existing.getTicketCategoryId() != null
                    && !existing.getTicketCategoryId().isBlank()) {
                int guests = existing.getNumberOfGuests() > 0
                    ? existing.getNumberOfGuests()
                    : 1;
                jdbcTemplate.update(
                    "UPDATE activity_ticket_categories " +
                        "SET available_capacity = LEAST(capacity, available_capacity + ?) " +
                        "WHERE id = ? AND activity_id = ?",
                    guests,
                    existing.getTicketCategoryId(),
                    existing.getId());
            }
        }
        return cancelled;
    }

	@Override
	public List<ActivityBookingVendorResponse> getAllBookings() {
		return jdbcTemplate.query(getAllBookingsSql, vendorBookingRowMapper);
	}

	@Override
	public List<ActivityBookingVendorResponse> getBookingsByActivityId(String activityId) {
		return jdbcTemplate.query(
                getBookingsByActivityIdSql,
                vendorBookingRowMapper,
                activityId,
                activityId);
	}

	@Override
	public List<ActivityBookingVendorResponse> getBookingsByVendorId(String vendorId) {
		return jdbcTemplate.query(
                getBookingsByVendorIdSql,
                vendorBookingRowMapper,
                vendorId,
                vendorId,
                vendorId);
	}
}

