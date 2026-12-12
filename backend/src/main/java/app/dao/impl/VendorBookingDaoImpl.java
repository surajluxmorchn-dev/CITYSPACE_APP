
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorBookingDao;
import app.dao.VendorRestrictionDao;
import app.dao.VendorStatusDao;
import app.util.VendorStatus;
import app.entity.VendorBooking;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorBookingDaoImpl implements VendorBookingDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	private VendorRestrictionDao restrictionDao;
	@Autowired
	private VendorStatusDao statusDao;

	@Value("${vendor.booking.insert}")
	private String insertQuery;

	@Value("${vendor.booking.findById}")
	private String findByIdQuery;

	@Value("${vendor.booking.findByVendorId}")
	private String findByVendorIdQuery;

	@Value("${vendor.booking.count}")
	private String countQuery;

	@Value("${vendor.booking.completedCount}")
	private String completedCountQuery;

	@Value("${vendor.booking.cancelledCount}")
	private String cancelledCountQuery;

	@Override
	@Transactional
	public VendorBooking save(VendorBooking booking) {

		if (booking.getBookingId() != null) {
			throw new IllegalArgumentException("Booking already has an ID");
		}

		if (booking.getVendorId() == null || booking.getVendorId().isBlank() || booking.getCategory() == null
				|| booking.getBookingStatus() == null || booking.getBookingStatus().isBlank()) {

			throw new IllegalArgumentException("Vendor ID, category and booking status are required");
		}

		if (statusDao.findStatus(
				booking.getVendorId(),
				booking.getCategory())
				.orElseThrow(() -> new IllegalArgumentException("Vendor not found")) != VendorStatus.ACTIVE
				|| restrictionDao.isBookingRestricted(booking.getVendorId(), booking.getCategory())) {
			throw new IllegalStateException("Vendor is blocked or new bookings are disabled");
		}

		if (booking.getBookingDate() == null) {
			booking.setBookingDate(LocalDateTime.now());
		}

		GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

		int updated = jdbcTemplate.update(connection -> {

			PreparedStatement ps = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);

			ps.setString(1, booking.getVendorId());
			ps.setString(2, booking.getCategory().name());
			ps.setString(3, booking.getBookingStatus());

			ps.setTimestamp(4, Timestamp.valueOf(booking.getBookingDate()));

			return ps;

		}, keyHolder);

		if (updated != 1 || keyHolder.getKey() == null) {
			throw new IllegalStateException("Failed to save vendor booking");
		}

		booking.setBookingId(keyHolder.getKey().longValue());

		return booking;
	}

	@Override
	public Optional<VendorBooking> findById(Long bookingId) {

		return jdbcTemplate.query(findByIdQuery, ApplicationMapper.BOOKING, bookingId).stream().findFirst();
	}

	@Override
	public List<VendorBooking> findByVendorId(String vendorId) {

		return jdbcTemplate.query(findByVendorIdQuery, ApplicationMapper.BOOKING, vendorId);
	}

	@Override
	public Long countBookings(String vendorId) {

		Long count = jdbcTemplate.queryForObject(countQuery, Long.class, vendorId);

		return count == null ? 0L : count;
	}

	@Override
	public Long countCompletedBookings(String vendorId) {

		Long count = jdbcTemplate.queryForObject(completedCountQuery, Long.class, vendorId);

		return count == null ? 0L : count;
	}

	@Override
	public Long countCancelledBookings(String vendorId) {

		Long count = jdbcTemplate.queryForObject(cancelledCountQuery, Long.class, vendorId);

		return count == null ? 0L : count;
	}
}
