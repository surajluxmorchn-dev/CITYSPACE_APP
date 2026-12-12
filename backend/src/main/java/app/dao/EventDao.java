package app.dao;

import java.util.List;

import app.entity.Category;
import app.entity.Event;

public interface EventDao {
    List<Event> findAll(String vendorId, String eventId);

    Event findById(String vendorId, String eventId);

    Event lockEvent(String vendorId, String eventId);

    String nextEventId();

    int add(String vendorId, Event event);

    int update(String vendorId, Event event);

    int syncPrimaryArtist(String vendorId, String eventId);

    int delete(String vendorId, String eventId);

    Event lockEventForDelete(String vendorId, String eventId);
    long countEventBookings(String vendorId, String eventId);
    List<String> findArtistImagePaths(String vendorId, String eventId);
    List<String> findPhotoPaths(String vendorId, String eventId);
    void deleteEventChildren(String vendorId, String eventId);
    List<Event> getAllEvents();

    List<Category> getEventCategories();

    Event getEventById(String eventId);

    List<Event> getEventsByCategory(String categoryId);

    List<Event> getEventsBySubcategory(String subcategoryId);

    List<Event> getEventsByLocation(String location);

    List<Event> searchEventsByName(String name);

    List<Event> getEventsByDate(String fromDate, String toDate);

    List<Event> getEventsByVendor(String vendorId);

    List<Event> getEventsByUser(String userId);

    List<Event> getNearbyEvents(
            double latitude, double longitude, double radiusKm);

    String createEvent(Event event);

    String updateEvent(Event event);

    String deleteEvent(String eventId);

    String updateEventStatus(String eventId, String status);

    String updateArtistDetails(String eventId, Event event);

    String updateTicketMultipliers(
            String eventId,
            Double vipMultiplier,
            Double premiumMultiplier);


}
