package app.service;

import java.util.List;

import app.dto.VendorRegistrationDto;
import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;

public interface VendorRegistrationService {

    VendorRegistrationDto<Vendor> createVendor(Vendor vendor);
    VendorRegistrationDto<Vendor> getVendor(String vendorId);
    List<VendorRegistrationDto<Vendor>> searchVendors(String search);

    VendorRegistrationDto<StoreRegistration> createStore(
            StoreRegistration registration);
    VendorRegistrationDto<StoreRegistration> getStore(String vendorId);
    List<VendorRegistrationDto<StoreRegistration>> searchStores(String search);

    VendorRegistrationDto<PlayVenueRegistration> createPlayVenue(
            PlayVenueRegistration registration);
    VendorRegistrationDto<PlayVenueRegistration> getPlayVenue(String id);
    List<VendorRegistrationDto<PlayVenueRegistration>> getPlayVenuesByVendor(
            String vendorId);
    List<VendorRegistrationDto<PlayVenueRegistration>> searchPlayVenues(
            String search);

    VendorRegistrationDto<ActivityRegistration> createActivity(
            ActivityRegistration registration);
    VendorRegistrationDto<ActivityRegistration> getActivity(String id);
    List<VendorRegistrationDto<ActivityRegistration>> getActivitiesByVendor(
            String vendorId);
    List<VendorRegistrationDto<ActivityRegistration>> searchActivities(
            String search);

    VendorRegistrationDto<DiningRegistration> createDining(
            DiningRegistration registration);
    VendorRegistrationDto<DiningRegistration> getDining(String vendorId);
    List<VendorRegistrationDto<DiningRegistration>> searchDining(String search);

    VendorRegistrationDto<EventsRegistrationEntity> createEvent(
            EventsRegistrationEntity registration);
    VendorRegistrationDto<EventsRegistrationEntity> getEvent(String vendorId);
    List<VendorRegistrationDto<EventsRegistrationEntity>> searchEvents(
            String search);
}
