package app.dao;

import app.util.VendorCategory;

public interface VendorRestrictionDao {

	int updateBookingRestriction(String vendorId, VendorCategory category, boolean enabled);

	int updatePayoutRestriction(String vendorId, VendorCategory category, boolean enabled);

	boolean isBookingRestricted(String vendorId, VendorCategory category);

	boolean isPayoutRestricted(String vendorId, VendorCategory category);
}