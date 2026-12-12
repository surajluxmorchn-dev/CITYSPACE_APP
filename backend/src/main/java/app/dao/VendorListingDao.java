
package app.dao;

import java.util.List;
import java.util.Optional;

import app.dto.VendorListingDto;
import app.dto.VendorListingVisibilityDto;
import app.util.VendorCategory;

public interface VendorListingDao {

    // MANUAL HIDE LISTINGS

    int hideAllListings(
            String vendorId,
            VendorCategory category);

    // MANUAL SHOW LISTINGS

    int showAllListings(
            String vendorId,
            VendorCategory category);

    // COUNT ACTUAL VISIBLE LISTINGS

    Long countVisibleListings(
            String vendorId,
            VendorCategory category);

    // GET ALL ACTIVE VENDORS

    List<VendorListingDto> findAllVisible();

    // GET ACTIVE VENDORS BY CATEGORY

    List<VendorListingDto> findVisibleByCategory(
            VendorCategory category);

    // PARTICULAR VENDOR VISIBILITY

    Optional<VendorListingVisibilityDto> findVendorVisibility(
            String vendorId,
            VendorCategory category);

    // COUNT VISIBLE VENDOR REGISTRATIONS

    Long countVisibleRegistrations(
            String vendorId,
            VendorCategory category);
}
