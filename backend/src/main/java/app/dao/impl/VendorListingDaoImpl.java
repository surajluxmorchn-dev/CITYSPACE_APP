
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorListingDao;
import app.dto.VendorListingDto;
import app.dto.VendorListingVisibilityDto;
import app.mapper.ApplicationMapper;
import app.exception.GlobalException.BadRequestException;
import app.exception.GlobalException.ConflictException;
import app.exception.GlobalException.NotFoundException;
import app.util.VendorCategory;
import app.util.VendorStatus;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorListingDaoImpl implements VendorListingDao {

    private final JdbcTemplate jdbcTemplate;

    // ==========================================
    // MANUAL HIDE LISTING QUERIES
    // ==========================================

    @Value("${vendor.listings.hideDining}")
    private String hideDiningQuery;

    @Value("${vendor.listings.hideEvents}")
    private String hideEventsQuery;

    // ==========================================
    // MANUAL SHOW LISTING QUERIES
    // ==========================================

    @Value("${vendor.listings.showDining}")
    private String showDiningQuery;

    @Value("${vendor.listings.showEvents}")
    private String showEventsQuery;

    // ==========================================
    // COUNT ACTUAL LISTING QUERIES
    // ==========================================

    @Value("${vendor.listings.countDining}")
    private String countDiningQuery;

    @Value("${vendor.listings.countEvents}")
    private String countEventsQuery;

    // ==========================================
    // AUTOMATIC LISTING VISIBILITY QUERIES
    // ==========================================

    @Value("${vendor.listings.findAllVisible}")
    private String findAllVisibleQuery;

    @Value("${vendor.listings.findVisibleDining}")
    private String findVisibleDiningQuery;

    @Value("${vendor.listings.findVisibleEvents}")
    private String findVisibleEventsQuery;

    // ==========================================
    // PARTICULAR VENDOR VISIBILITY QUERIES
    // ==========================================

    @Value("${vendor.listings.visibilityDining}")
    private String visibilityDiningQuery;

    @Value("${vendor.listings.visibilityEvents}")
    private String visibilityEventsQuery;

    // ==========================================
    // COUNT VISIBLE REGISTRATION QUERIES
    // ==========================================

    @Value("${vendor.listings.visibleDiningRegistrationCount}")
    private String visibleDiningRegistrationCountQuery;

    @Value("${vendor.listings.visibleEventsRegistrationCount}")
    private String visibleEventsRegistrationCountQuery;

    // ==========================================
    // CONSTRUCTOR INJECTION
    // ==========================================

    public VendorListingDaoImpl(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    // ==========================================
    // 1. HIDE ALL LISTINGS
    // ==========================================

    @Override
    @Transactional
    public int hideAllListings(
            String vendorId,
            VendorCategory category) {

        validate(vendorId, category);

        String id = vendorId.trim();

        findVendorVisibility(id, category)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Vendor not found: " + id));

        String query;

        if (category == VendorCategory.DINING) {

            query = hideDiningQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = hideEventsQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        /*
         * Legacy manual listing operation.
         * Requires separate listing tables.
         */

        return jdbcTemplate.update(
                query,
                id);
    }

    // ==========================================
    // 2. SHOW ALL LISTINGS
    // ==========================================

    @Override
    @Transactional
    public int showAllListings(
            String vendorId,
            VendorCategory category) {

        validate(vendorId, category);

        String id = vendorId.trim();

        // CHECK CURRENT VENDOR STATUS

        VendorListingVisibilityDto vendor =
                findVendorVisibility(id, category)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Vendor not found: " + id));

        // PREVENT SHOWING INACTIVE VENDOR LISTINGS

        if (vendor.getVendorStatus()
                != VendorStatus.ACTIVE) {

            throw new ConflictException(
                    "Inactive vendor listings cannot be shown");
        }

        String query;

        if (category == VendorCategory.DINING) {

            query = showDiningQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = showEventsQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        /*
         * Legacy manual listing operation.
         * Requires separate listing tables.
         */

        return jdbcTemplate.update(
                query,
                id);
    }

    // ==========================================
    // 3. COUNT ACTUAL VISIBLE LISTINGS
    // ==========================================

    @Override
    public Long countVisibleListings(
            String vendorId,
            VendorCategory category) {

        validate(vendorId, category);

        String id = vendorId.trim();

        VendorListingVisibilityDto vendor =
                findVendorVisibility(id, category)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Vendor not found: " + id));

        // BLOCKED VENDORS HAVE NO PUBLIC LISTINGS

        if (vendor.getVendorStatus()
                != VendorStatus.ACTIVE) {

            return 0L;
        }

        String query;

        if (category == VendorCategory.DINING) {

            query = countDiningQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = countEventsQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        Long count = jdbcTemplate.queryForObject(
                query,
                Long.class,
                id);

        return count == null ? 0L : count;
    }

    // ==========================================
    // 4. GET ALL VISIBLE VENDORS
    // ==========================================

    @Override
    public List<VendorListingDto> findAllVisible() {

        return jdbcTemplate.query(
                findAllVisibleQuery,
                ApplicationMapper.VENDOR_LISTING);
    }

    // ==========================================
    // 5. GET VISIBLE VENDORS BY CATEGORY
    // ==========================================

    @Override
    public List<VendorListingDto> findVisibleByCategory(
            VendorCategory category) {

        if (category == null) {

            return findAllVisible();
        }

        String query;

        if (category == VendorCategory.DINING) {

            query = findVisibleDiningQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = findVisibleEventsQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        return jdbcTemplate.query(
                query,
                ApplicationMapper.VENDOR_LISTING);
    }

    // ==========================================
    // 6. PARTICULAR VENDOR LISTING VISIBILITY
    // ==========================================

    @Override
    public Optional<VendorListingVisibilityDto>
            findVendorVisibility(
                    String vendorId,
                    VendorCategory category) {

        validate(vendorId, category);

        String query;

        if (category == VendorCategory.DINING) {

            query = visibilityDiningQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = visibilityEventsQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        List<VendorListingVisibilityDto> result =
                jdbcTemplate.query(
                        query,
                        ApplicationMapper.VENDOR_LISTING_VISIBILITY,
                        vendorId.trim());

        if (result.size() > 1) {

            throw new ConflictException(
                    "Duplicate vendor records found: "
                            + vendorId);
        }

        return result.stream().findFirst();
    }

    // ==========================================
    // 7. COUNT VISIBLE VENDOR REGISTRATIONS
    // ==========================================

    @Override
    public Long countVisibleRegistrations(
            String vendorId,
            VendorCategory category) {

        validate(vendorId, category);

        String query;

        if (category == VendorCategory.DINING) {

            query = visibleDiningRegistrationCountQuery;

        } else if (category == VendorCategory.EVENTS) {

            query = visibleEventsRegistrationCountQuery;

        } else {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }

        Long count = jdbcTemplate.queryForObject(
                query,
                Long.class,
                vendorId.trim());

        return count == null ? 0L : count;
    }

    // ==========================================
    // 8. VALIDATE INPUT
    // ==========================================

    private void validate(
            String vendorId,
            VendorCategory category) {

        if (vendorId == null
                || vendorId.isBlank()) {

            throw new BadRequestException(
                    "Vendor ID is required");
        }

        if (category == null) {

            throw new BadRequestException(
                    "Vendor category is required");
        }

        if (category != VendorCategory.DINING
                && category != VendorCategory.EVENTS) {

            throw new BadRequestException(
                    "Unsupported vendor category");
        }
    }
}
