package app.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.converter.JsonListConverter;
import app.converter.JsonStringMapConverter;
import app.dao.VendorRegistrationDao;
import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorRegistrationDaoImpl implements VendorRegistrationDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendor.registration.insert}")
    private String insertVendorSql;
    @Value("${vendor.registration.byId}")
    private String vendorByIdSql;
    @Value("${vendor.registration.search}")
    private String searchVendorsSql;
    @Value("${vendor.registration.exists}")
    private String vendorExistsSql;

    @Value("${store.registration.insert}")
    private String insertStoreSql;
    @Value("${store.registration.byVendorId}")
    private String storeByVendorIdSql;
    @Value("${store.registration.search}")
    private String searchStoresSql;
    @Value("${store.registration.exists}")
    private String storeExistsSql;

    @Value("${playVenue.registration.insert}")
    private String insertPlayVenueSql;
    @Value("${playVenue.registration.byId}")
    private String playVenueByIdSql;
    @Value("${playVenue.registration.byVendorId}")
    private String playVenuesByVendorIdSql;
    @Value("${playVenue.registration.search}")
    private String searchPlayVenuesSql;
    @Value("${playVenue.registration.exists}")
    private String playVenueExistsSql;

    @Value("${activity.registration.insert}")
    private String insertActivitySql;
    @Value("${activity.registration.byId}")
    private String activityByIdSql;
    @Value("${activity.registration.byVendorId}")
    private String activitiesByVendorIdSql;
    @Value("${activity.registration.search}")
    private String searchActivitiesSql;
    @Value("${activity.registration.exists}")
    private String activityExistsSql;

    @Value("${dining.registration.insert}")
    private String insertDiningSql;
    @Value("${dining.registration.byVendorId}")
    private String diningByVendorIdSql;
    @Value("${dining.registration.search}")
    private String searchDiningSql;
    @Value("${dining.registration.exists}")
    private String diningExistsSql;

    @Value("${events.registration.insert}")
    private String insertEventSql;
    @Value("${events.registration.byVendorId}")
    private String eventByVendorIdSql;
    @Value("${events.registration.search}")
    private String searchEventsSql;
    @Value("${events.registration.exists}")
    private String eventExistsSql;

    private final RowMapper<Vendor> vendorMapper =
            BeanPropertyRowMapper.newInstance(Vendor.class);
    private final RowMapper<StoreRegistration> storeMapper =
            BeanPropertyRowMapper.newInstance(StoreRegistration.class);
    private final RowMapper<PlayVenueRegistration> playVenueMapper =
            this::mapPlayVenue;
    private final RowMapper<ActivityRegistration> activityMapper =
            this::mapActivity;
    private final JsonStringMapConverter mapConverter =
            new JsonStringMapConverter();
    private final JsonListConverter listConverter = new JsonListConverter();

    public VendorRegistrationDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsVendor(String vendorId) {
        return exists(vendorExistsSql, vendorId);
    }

    @Override
    @Transactional
    public Vendor saveVendor(Vendor vendor) {
        jdbcTemplate.update(
                insertVendorSql,
                vendor.getVendorId(),
                vendor.getFirstName(),
                vendor.getLastName(),
                vendor.getVendorName(),
                vendor.getVendorEmail(),
                vendor.getStatus());
        return vendor;
    }

    @Override
    public Optional<Vendor> findVendor(String vendorId) {
        return first(vendorByIdSql, vendorMapper, vendorId);
    }

    @Override
    public List<Vendor> findVendors(String search) {
        return jdbcTemplate.query(searchVendorsSql, vendorMapper, search, search);
    }

    @Override
    public boolean existsStore(String vendorId) {
        return exists(storeExistsSql, vendorId);
    }

    @Override
    @Transactional
    public StoreRegistration saveStore(StoreRegistration registration) {
        jdbcTemplate.update(
                insertStoreSql,
                registration.getCategoryId(),
                registration.getVendorId(),
                registration.getFirstName(),
                registration.getLastName(),
                registration.getPhoneNumber(),
                registration.getEmail(),
                registration.getStoreName(),
                registration.getBusinessType(),
                registration.getStoreDescription(),
                registration.getStoreCategory(),
                registration.getMainCategory(),
                registration.getOrderProcessingTime(),
                registration.getReturnPolicy(),
                registration.getReturnWindow(),
                registration.getCancellationPolicy(),
                registration.getGiftWrapping(),
                registration.getStreetAddress(),
                registration.getAddressType(),
                registration.getCity(),
                registration.getArea(),
                registration.getState(),
                registration.getPostalCode(),
                registration.getLatitude(),
                registration.getLongitude(),
                registration.getStoreLogo(),
                registration.getCreatedAt());
        return registration;
    }

    @Override
    public Optional<StoreRegistration> findStore(String vendorId) {
        return first(storeByVendorIdSql, storeMapper, vendorId);
    }

    @Override
    public List<StoreRegistration> findStores(String search) {
        return jdbcTemplate.query(searchStoresSql, storeMapper, search, search);
    }

    @Override
    public boolean existsPlayVenue(String id) {
        return exists(playVenueExistsSql, id);
    }

    @Override
    @Transactional
    public PlayVenueRegistration savePlayVenue(
            PlayVenueRegistration registration) {
        jdbcTemplate.update(
                insertPlayVenueSql,
                registration.getId(),
                registration.getVendorId(),
                registration.getVenueName(),
                registration.getCategory(),
                registration.getSuitableAgeRange(),
                registration.getCapacity(),
                registration.getIndoorOutdoorType(),
                registration.getAdultSupervisionRequired(),
                registration.getFirstAidAvailable(),
                registration.getSafetyEquipment(),
                registration.getTrainedStaffAvailable(),
                registration.getSafetyInstructionsProvided(),
                registration.getParkingAvailable(),
                registration.getRestroomsAvailable(),
                registration.getFoodBeveragesAvailable(),
                registration.getSeatingWaitingArea(),
                registration.getBirthdayPartyBookings(),
                registration.getLockerFacility(),
                registration.getAccessibilityInformation(),
                registration.getVenueDescription(),
                registration.getAddress(),
                mapConverter.convertToDatabaseColumn(
                        registration.getWorkingDaysHours()),
                registration.getContactName(),
                registration.getEmail(),
                registration.getPhone(),
                listConverter.convertToDatabaseColumn(
                        registration.getVenueImages()),
                registration.getTermsAccepted(),
                registration.getPrivacyPolicyAccepted(),
                registration.getCreatedAt());
        return registration;
    }

    @Override
    public Optional<PlayVenueRegistration> findPlayVenue(String id) {
        return first(playVenueByIdSql, playVenueMapper, id);
    }

    @Override
    public List<PlayVenueRegistration> findPlayVenuesByVendor(String vendorId) {
        return jdbcTemplate.query(
                playVenuesByVendorIdSql, playVenueMapper, vendorId);
    }

    @Override
    public List<PlayVenueRegistration> findPlayVenues(String search) {
        return jdbcTemplate.query(
                searchPlayVenuesSql, playVenueMapper, search, search);
    }

    @Override
    public boolean existsActivity(String id) {
        return exists(activityExistsSql, id);
    }

    @Override
    @Transactional
    public ActivityRegistration saveActivity(ActivityRegistration registration) {
        jdbcTemplate.update(
                insertActivitySql,
                registration.getId(),
                registration.getVendorId(),
                registration.getActivityName(),
                registration.getActivityCategory(),
                registration.getProviderType(),
                registration.getSuitableAgeRange(),
                registration.getDuration(),
                registration.getMinimumParticipants(),
                registration.getMaximumParticipants(),
                registration.getActivityDescription(),
                registration.getLocationDetails(),
                mapConverter.convertToDatabaseColumn(
                        registration.getWorkingDaysHours()),
                registration.getContactName(),
                registration.getEmail(),
                registration.getPhone(),
                listConverter.convertToDatabaseColumn(
                        registration.getActivityImages()),
                registration.getTermsAccepted(),
                registration.getPrivacyPolicyAccepted(),
                registration.getCreatedAt());
        return registration;
    }

    @Override
    public Optional<ActivityRegistration> findActivity(String id) {
        return first(activityByIdSql, activityMapper, id);
    }

    @Override
    public List<ActivityRegistration> findActivitiesByVendor(String vendorId) {
        return jdbcTemplate.query(
                activitiesByVendorIdSql, activityMapper, vendorId);
    }

    @Override
    public List<ActivityRegistration> findActivities(String search) {
        return jdbcTemplate.query(searchActivitiesSql, activityMapper, search, search);
    }

    @Override
    public boolean existsDining(String vendorId) {
        return exists(diningExistsSql, vendorId);
    }

    @Override
    @Transactional
    public DiningRegistration saveDining(DiningRegistration registration) {
        jdbcTemplate.update(
                insertDiningSql,
                registration.getCategoryId(),
                registration.getVendorId(),
                registration.getRegistrationType(),
                registration.getVendorName(),
                registration.getVendorContact(),
                registration.getVendorEmail(),
                registration.getBusinessName(),
                registration.getBusinessType(),
                registration.getAirConditioned(),
                registration.getBookingCharges(),
                registration.getCity(),
                registration.getAddress(),
                registration.getState(),
                registration.getPinCode(),
                registration.getDescription(),
                registration.getFoodPreference(),
                registration.getBusinessLogo(),
                registration.getAgreementAccepted(),
                registration.getTermsAccepted(),
                registration.getPrivacyPolicyAccepted(),
                enumName(registration.getVendorStatus()),
                registration.getCreatedAt(),
                registration.getUpdatedAt());
        return registration;
    }

    @Override
    public Optional<DiningRegistration> findDining(String vendorId) {
        return first(diningByVendorIdSql, ApplicationMapper.DINING, vendorId);
    }

    @Override
    public List<DiningRegistration> findDiningRegistrations(String search) {
        return jdbcTemplate.query(
                searchDiningSql, ApplicationMapper.DINING, search, search);
    }

    @Override
    public boolean existsEvent(String vendorId) {
        return exists(eventExistsSql, vendorId);
    }

    @Override
    @Transactional
    public EventsRegistrationEntity saveEvent(
            EventsRegistrationEntity registration) {
        jdbcTemplate.update(
                insertEventSql,
                registration.getCategoryId(),
                registration.getVendorId(),
                registration.getFirstName(),
                registration.getLastName(),
                registration.getPhoneNumber(),
                registration.getEmail(),
                registration.getRegistrationType(),
                registration.getEventName(),
                registration.getTotalEventCapacity(),
                registration.getEventDescription(),
                registration.getEventLocation(),
                registration.getCity(),
                registration.getArea(),
                registration.getState(),
                registration.getPinCode(),
                registration.getLatitude(),
                registration.getLongitude(),
                registration.getStartDate(),
                registration.getEndDate(),
                registration.getTotalDays(),
                registration.getEventStartTime(),
                registration.getEventEndTime(),
                registration.getAgreementAccepted(),
                enumName(registration.getVendorStatus()),
                registration.getCreatedAt(),
                registration.getUpdatedAt());
        return registration;
    }

    @Override
    public Optional<EventsRegistrationEntity> findEvent(String vendorId) {
        return first(eventByVendorIdSql, ApplicationMapper.EVENTS, vendorId);
    }

    @Override
    public List<EventsRegistrationEntity> findEventRegistrations(String search) {
        return jdbcTemplate.query(
                searchEventsSql, ApplicationMapper.EVENTS, search, search);
    }

    private boolean exists(String sql, String id) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class, id);
        return count != null && count > 0;
    }

    private <T> Optional<T> first(String sql, RowMapper<T> mapper, Object... args) {
        return jdbcTemplate.query(sql, mapper, args).stream().findFirst();
    }

    private PlayVenueRegistration mapPlayVenue(ResultSet rs, int rowNum)
            throws SQLException {
        PlayVenueRegistration registration = new PlayVenueRegistration();
        registration.setId(rs.getString("id"));
        registration.setVendorId(rs.getString("vendor_id"));
        registration.setVenueName(rs.getString("venue_name"));
        registration.setCategory(rs.getString("category"));
        registration.setSuitableAgeRange(rs.getString("suitable_age_range"));
        registration.setCapacity(nullableInteger(rs, "capacity"));
        registration.setIndoorOutdoorType(rs.getString("indoor_outdoor_type"));
        registration.setAdultSupervisionRequired(
                nullableBoolean(rs, "adult_supervision_required"));
        registration.setFirstAidAvailable(nullableBoolean(rs, "first_aid_available"));
        registration.setSafetyEquipment(rs.getString("safety_equipment"));
        registration.setTrainedStaffAvailable(
                nullableBoolean(rs, "trained_staff_available"));
        registration.setSafetyInstructionsProvided(
                nullableBoolean(rs, "safety_instructions_provided"));
        registration.setParkingAvailable(nullableBoolean(rs, "parking_available"));
        registration.setRestroomsAvailable(nullableBoolean(rs, "restrooms_available"));
        registration.setFoodBeveragesAvailable(
                nullableBoolean(rs, "food_beverages_available"));
        registration.setSeatingWaitingArea(
                nullableBoolean(rs, "seating_waiting_area"));
        registration.setBirthdayPartyBookings(
                nullableBoolean(rs, "birthday_party_bookings"));
        registration.setLockerFacility(nullableBoolean(rs, "locker_facility"));
        registration.setAccessibilityInformation(
                rs.getString("accessibility_information"));
        registration.setVenueDescription(rs.getString("venue_description"));
        registration.setAddress(rs.getString("address"));
        registration.setWorkingDaysHours(mapConverter.convertToEntityAttribute(
                rs.getString("working_days_hours")));
        registration.setContactName(rs.getString("contact_name"));
        registration.setEmail(rs.getString("email"));
        registration.setPhone(rs.getString("phone"));
        registration.setVenueImages(listConverter.convertToEntityAttribute(
                rs.getString("venue_images")));
        registration.setTermsAccepted(nullableBoolean(rs, "terms_accepted"));
        registration.setPrivacyPolicyAccepted(
                nullableBoolean(rs, "privacy_policy_accepted"));
        registration.setCreatedAt(localDateTime(rs, "created_at"));
        return registration;
    }

    private ActivityRegistration mapActivity(ResultSet rs, int rowNum)
            throws SQLException {
        ActivityRegistration registration = new ActivityRegistration();
        registration.setId(rs.getString("id"));
        registration.setVendorId(rs.getString("vendor_id"));
        registration.setActivityName(rs.getString("activity_name"));
        registration.setActivityCategory(rs.getString("activity_category"));
        registration.setProviderType(rs.getString("provider_type"));
        registration.setSuitableAgeRange(rs.getString("suitable_age_range"));
        registration.setDuration(nullableInteger(rs, "duration"));
        registration.setMinimumParticipants(
                nullableInteger(rs, "minimum_participants"));
        registration.setMaximumParticipants(
                nullableInteger(rs, "maximum_participants"));
        registration.setActivityDescription(
                rs.getString("activity_description"));
        registration.setLocationDetails(rs.getString("location_details"));
        registration.setWorkingDaysHours(mapConverter.convertToEntityAttribute(
                rs.getString("working_days_hours")));
        registration.setContactName(rs.getString("contact_name"));
        registration.setEmail(rs.getString("email"));
        registration.setPhone(rs.getString("phone"));
        registration.setActivityImages(listConverter.convertToEntityAttribute(
                rs.getString("activity_images")));
        registration.setTermsAccepted(nullableBoolean(rs, "terms_accepted"));
        registration.setPrivacyPolicyAccepted(
                nullableBoolean(rs, "privacy_policy_accepted"));
        registration.setCreatedAt(localDateTime(rs, "created_at"));
        return registration;
    }

    private Integer nullableInteger(ResultSet rs, String column)
            throws SQLException {
        return rs.getObject(column, Integer.class);
    }

    private Boolean nullableBoolean(ResultSet rs, String column)
            throws SQLException {
        return rs.getObject(column, Boolean.class);
    }

    private java.time.LocalDateTime localDateTime(ResultSet rs, String column)
            throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }

}
