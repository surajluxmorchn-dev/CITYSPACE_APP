package app.service;

import java.util.List;
import app.dto.EventDto;
import app.dto.EventResponseDto;
import app.entity.Event;
import app.dto.CategoryResponse;
import org.springframework.web.multipart.MultipartFile;

public interface EventService {

    List<EventDto> list(
            String vendorId,
            String eventId
    );

    String add(
            String vendorId,
            EventDto dto,
            List<MultipartFile> files
    );


    List<CategoryResponse> getEventCategories(
            Double latitude, Double longitude, double radiusKm, String location);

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
			
    String update(
            String vendorId,
            String eventId,
            EventDto dto,
            List<MultipartFile> files
    );

    String save(
            String vendorId,
            String eventId,
            EventDto dto,
            List<MultipartFile> files
    );

    void delete(
            String vendorId,
            String eventId
    );
	
	 List<EventResponseDto> getAllEvent();

    EventResponseDto getEventsById(String eventId);

	List<Event> getAllEvents();




}