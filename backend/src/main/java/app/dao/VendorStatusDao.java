
package app.dao;

import java.util.Optional;

import app.util.VendorCategory;
import app.util.VendorStatus;

public interface VendorStatusDao {

	// ==========================================
	// 1. FIND VENDOR STATUS
	// Retrieves ACTIVE or BLOCKED status
	// using the vendor ID and category.
	// ==========================================

	Optional<VendorStatus> findStatus(
			String vendorId,
			VendorCategory category);

	// ==========================================
	// 2. CHANGE VENDOR STATUS
	// ACTIVE -> BLOCKED
	// BLOCKED -> ACTIVE
	// ==========================================

	boolean changeStatus(
			String vendorId,
			VendorCategory category,
			VendorStatus expected,
			VendorStatus newStatus);

	// ==========================================
	// 3. COUNT CURRENTLY BLOCKED VENDORS
	// Returns total vendors with BLOCKED status
	// across all registration categories.
	// ==========================================

	Long countBlockedVendors();
}
