package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;

public interface VendorRegistrationDao {

    boolean existsVendor(String vendorId);
    Vendor saveVendor(Vendor vendor);
    Optional<Vendor> findVendor(String vendorId);
    List<Vendor> findVendors(String search);

    boolean existsStore(String vendorId);
    StoreRegistration saveStore(StoreRegistration registration);
    Optional<StoreRegistration> findStore(String vendorId);
    List<StoreRegistration> findStores(String search);

    boolean existsPlayVenue(String id);
    PlayVenueRegistration savePlayVenue(PlayVenueRegistration registration);
    Optional<PlayVenueRegistration> findPlayVenue(String id);
    List<PlayVenueRegistration> findPlayVenuesByVendor(String vendorId);
    List<PlayVenueRegistration> findPlayVenues(String search);

    boolean existsActivity(String id);
    ActivityRegistration saveActivity(ActivityRegistration registration);
    Optional<ActivityRegistration> findActivity(String id);
    List<ActivityRegistration> findActivitiesByVendor(String vendorId);
    List<ActivityRegistration> findActivities(String search);

    boolean existsDining(String vendorId);
    DiningRegistration saveDining(DiningRegistration registration);
    Optional<DiningRegistration> findDining(String vendorId);
    List<DiningRegistration> findDiningRegistrations(String search);

    boolean existsEvent(String vendorId);
    EventsRegistrationEntity saveEvent(EventsRegistrationEntity registration);
    Optional<EventsRegistrationEntity> findEvent(String vendorId);
    List<EventsRegistrationEntity> findEventRegistrations(String search);
}
