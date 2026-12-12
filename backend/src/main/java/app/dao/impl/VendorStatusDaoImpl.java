
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorStatusDao;
import app.util.VendorCategory;
import app.util.VendorStatus;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorStatusDaoImpl implements VendorStatusDao {

	// ==========================================
	// JDBC TEMPLATE
	// ==========================================

	private final JdbcTemplate jdbcTemplate;

	// ==========================================
	// SQL QUERIES FROM sql.properties
	// ==========================================

	@Value("${vendor.status.findDining}")
	private String findDiningStatusQuery;

	@Value("${vendor.status.findEvents}")
	private String findEventsStatusQuery;

	@Value("${vendor.status.findActivity}")
	private String findActivityStatusQuery;

	@Value("${vendor.status.findPlay}")
	private String findPlayStatusQuery;

	@Value("${vendor.status.findStore}")
	private String findStoreStatusQuery;

	@Value("${vendor.status.changeDining}")
	private String changeDiningQuery;

	@Value("${vendor.status.changeEvents}")
	private String changeEventsQuery;

	@Value("${vendor.status.changeActivity}")
	private String changeActivityQuery;

	@Value("${vendor.status.changePlay}")
	private String changePlayQuery;

	@Value("${vendor.status.changeStore}")
	private String changeStoreQuery;

	@Value("${vendor.status.blockedCount}")
	private String blockedCountQuery;

	// ==========================================
	// CONSTRUCTOR INJECTION
	// ==========================================

	public VendorStatusDaoImpl(JdbcTemplate jdbcTemplate) {

		this.jdbcTemplate = jdbcTemplate;
	}

	// ==========================================
	// 1. FIND VENDOR STATUS
	//
	// Business Logic:
	// 1. Validate vendor ID.
	// 2. Search the registration and status tables for the requested category.
	// 3. Return Optional.empty if not found.
	// 4. Reject duplicate vendor IDs within that category.
	// 5. Convert DB status to VendorStatus enum.
	// ==========================================

	@Override
	public Optional<VendorStatus> findStatus(
			String vendorId,
			VendorCategory category) {

		if (vendorId == null || vendorId.isBlank()) {
			throw new IllegalArgumentException("Vendor ID is required");
		}

		String query = statusQuery(
				category,
				findDiningStatusQuery,
				findEventsStatusQuery,
				findActivityStatusQuery,
				findPlayStatusQuery,
				findStoreStatusQuery);
		List<String> statuses = jdbcTemplate.queryForList(
				query, String.class, vendorId);

		// Vendor not found
		if (statuses.isEmpty()) {
			return Optional.empty();
		}

		// Same vendor ID found in multiple tables
		if (statuses.size() > 1) {
			throw new IllegalStateException(
					"Vendor ID exists multiple times in category "
							+ category + ": " + vendorId);
		}

		String status = statuses.get(0);

		if (status == null) {
			throw new IllegalStateException("Vendor status is null: " + vendorId);
		}

		// Convert database value to enum
		return Optional.of(VendorStatus.valueOf(status));
	}

	// ==========================================
	// 2. CHANGE VENDOR STATUS
	//
	// Business Logic:
	// 1. Validate vendor ID and statuses.
	// 2. Prevent identical status transitions.
	// 3. Update native status or the category status record.
	// 4. Return true when the expected transition was applied.
	//
	// ACTIVE -> BLOCKED
	// BLOCKED -> ACTIVE
	//
	// Transaction rolls back if an exception
	// occurs after an update.
	// ==========================================

	@Override
	@Transactional
	public boolean changeStatus(
			String vendorId,
			VendorCategory category,
			VendorStatus expected,
			VendorStatus newStatus) {

		// Validate input
		if (vendorId == null || vendorId.isBlank()
				|| category == null
				|| expected == null || newStatus == null) {

			throw new IllegalArgumentException(
					"Vendor ID, category and statuses are required");
		}

		// Prevent ACTIVE -> ACTIVE
		// Prevent BLOCKED -> BLOCKED
		if (expected == newStatus) {

			throw new IllegalArgumentException("Expected and new status cannot be identical");
		}

		if (category == VendorCategory.DINING
				|| category == VendorCategory.EVENTS) {
			String query = statusQuery(
					category,
					changeDiningQuery,
					changeEventsQuery,
					null,
					null,
					null);
			int updated = jdbcTemplate.update(
					query,
					newStatus.name(),
					vendorId,
					expected.name());
			if (updated > 1) {
				throw new IllegalStateException(
						"Multiple vendor records found in category "
								+ category + ": " + vendorId);
			}
			return updated == 1;
		}

		String query = statusQuery(
				category,
				null,
				null,
				changeActivityQuery,
				changePlayQuery,
				changeStoreQuery);
		int updated = jdbcTemplate.update(
				query,
				vendorId,
				newStatus.name(),
				vendorId,
				expected.name(),
				vendorId,
				expected.name());
		if (updated > 2) {
			throw new IllegalStateException(
					"Multiple vendor records found in category "
							+ category + ": " + vendorId);
		}
		return updated > 0;
	}

	// ==========================================
	// 3. COUNT CURRENTLY BLOCKED VENDORS
	//
	// Business Logic:
	// 1. Execute blocked-count SQL query.
	// 2. Count BLOCKED rows across registration categories.
	// 3. Add the category counts.
	// 4. Return 0 if SQL result is null.
	//
	// Does not count historical BLOCKED actions.
	// ==========================================

	@Override
	public Long countBlockedVendors() {

		Long count = jdbcTemplate.queryForObject(blockedCountQuery, Long.class);

		return count == null ? 0L : count;
	}

	private String statusQuery(
			VendorCategory category,
			String diningQuery,
			String eventsQuery,
			String activityQuery,
			String playQuery,
			String storeQuery) {
		if (category == VendorCategory.DINING) {
			return diningQuery;
		}
		if (category == VendorCategory.EVENTS) {
			return eventsQuery;
		}
		if (category == VendorCategory.ACTIVITY) {
			return activityQuery;
		}
		if (category == VendorCategory.PLAY) {
			return playQuery;
		}
		if (category == VendorCategory.STORE) {
			return storeQuery;
		}
		throw new IllegalArgumentException(
				"Unsupported vendor category: " + category);
	}
}
