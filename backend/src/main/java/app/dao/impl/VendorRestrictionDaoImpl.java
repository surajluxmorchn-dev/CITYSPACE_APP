package app.dao.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorRestrictionDao;
import app.util.VendorCategory;

@Repository
@PropertySource("classpath:sql.properties")
public class VendorRestrictionDaoImpl implements VendorRestrictionDao {

	private final JdbcTemplate jdbcTemplate;

	@Value("${vendor.restriction.booking.upsert}")
	private String bookingUpsertSql;

	@Value("${vendor.restriction.payout.upsert}")
	private String payoutUpsertSql;

	@Value("${vendor.restriction.booking.check}")
	private String bookingCheckSql;

	@Value("${vendor.restriction.payout.check}")
	private String payoutCheckSql;

	public VendorRestrictionDaoImpl(JdbcTemplate jdbcTemplate) {

		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public int updateBookingRestriction(String vendorId, VendorCategory category, boolean enabled) {

		return jdbcTemplate.update(bookingUpsertSql, vendorId, category.name(), enabled);
	}

	@Override
	public int updatePayoutRestriction(String vendorId, VendorCategory category, boolean enabled) {

		return jdbcTemplate.update(payoutUpsertSql, vendorId, category.name(), enabled);
	}

	@Override
	public boolean isBookingRestricted(String vendorId, VendorCategory category) {

		Boolean result = jdbcTemplate.queryForObject(bookingCheckSql, Boolean.class, vendorId, category.name());

		return Boolean.TRUE.equals(result);
	}

	@Override
	public boolean isPayoutRestricted(String vendorId, VendorCategory category) {

		Boolean result = jdbcTemplate.queryForObject(payoutCheckSql, Boolean.class, vendorId, category.name());

		return Boolean.TRUE.equals(result);
	}
}