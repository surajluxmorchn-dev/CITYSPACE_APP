package app.service.impl;

import app.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventDto;
import app.dto.EventResponseDto;
import app.entity.Event;
import app.service.CloudinaryImageDeleteService;

import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;
import app.util.CommonEventUtil;
import static app.util.EventServiceSupport.*;
import app.util.DistanceCalculator;
import app.util.LocationUtil;
import app.dto.CategoryResponse;
import app.entity.Category;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventServiceImpl.class);

    private final EventDao dao;
    private final EventSettingsDao settings;
    private final CloudinaryImageUtil uploads;
    private final CloudinaryImageDeleteService cloudinaryDelete;

    private static final String IMAGE_TYPE = "banner";
    
    @Autowired
    private CommonEventUtil commonEventUtil;

    @Autowired
    private  EventDao eventDao;

    

    @Override
    public List<EventDto> list(String vendorId, String eventId) {
        vendor(settings, vendorId, false);
        return dao.findAll(vendorId, eventId)
                .stream()
                .map(event -> {
                    EventDto dto = copy(event, new EventDto());
                    dto.setEventId(event.getId());
                    dto.setEventImages(uploads.toSignedUrls(dto.getEventImages()));
                    if (StringUtils.hasText(dto.getArtistImage())) {
                        dto.setArtistImage(uploads.toSignedUrl(dto.getArtistImage()));
                    }
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public String add(String vendorId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        vendor(settings, vendorId, true);

        Event event = copy(dto, new Event());
        event.setId(dao.nextEventId());
        event.setVendorId(vendorId);
        event.setArtistImage(null);

        validateEvent(event);

        List<String> imageUrls = uploadBannerImages(vendorId, event.getId(), files);
        event.setEventImages(imageUrls);

        changed(dao.add(vendorId, event));
        return event.getId();
    }

    @Override
    @Transactional
    public String update(String vendorId, String eventId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        text(eventId, "eventId");
        vendor(settings, vendorId, true);

        Event event = lock(dao, vendorId, eventId);

        BeanUtils.copyProperties(
                dto,
                event,
                "id",
                "eventId",
                "vendorId",
                "userId",
                "eventImages",
                "createdAt",
                "createdBy",
                "updatedAt",
                "updatedBy",
                "rating",
                "mostVisited",
                "artistImage",
                "artistName",
                "artistBio",
                "artistHighlights",
                "vipMultiplier",
                "premiumMultiplier"
        );

        validateEvent(event);

        if (files != null && !files.isEmpty()) {
            List<String> newImages = uploadBannerImages(vendorId, eventId, files);
            event.setEventImages(newImages);
        } else if (dto.getEventImages() != null) {
            event.setEventImages(uploads.toStorageUrls(dto.getEventImages()));
        }

        changed(dao.update(vendorId, event));
        return eventId;
    }

    @Override
    @Transactional
    public void delete(String vendorId, String eventId) {
        text(eventId, "eventId");
        vendor(settings, vendorId, true);

        Event existing = found(dao.lockEventForDelete(vendorId, eventId));

        if (dao.countEventBookings(vendorId, eventId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event cannot be permanently deleted because booking history exists");
        }

        List<String> artistPaths = dao.findArtistImagePaths(vendorId, eventId);
        List<String> photoPaths = dao.findPhotoPaths(vendorId, eventId);

        dao.deleteEventChildren(vendorId, eventId);

        if (dao.delete(vendorId, eventId) != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event deletion failed");
        }

        if (existing.getEventImages() != null) {
            existing.getEventImages().forEach(this::deleteCloudinaryQuietly);
        }
        if (artistPaths != null) {
            artistPaths.forEach(this::deleteCloudinaryQuietly);
        }
        if (photoPaths != null) {
            photoPaths.forEach(this::deleteCloudinaryQuietly);
        }
    }

    @Override
    @Transactional
    public String save(String vendorId, String eventId, EventDto dto, List<MultipartFile> files) {
        require(dto != null, "Request is required");
        require(
                dto.getEventId() == null || Objects.equals(dto.getEventId(), eventId),
                "Body ID must match the query parameter; omit both IDs for create");

        if (eventId == null) {
            return add(vendorId, dto, files);
        }

        require(!eventId.isBlank(), "Invalid eventId");
        return update(vendorId, eventId, dto, files);
    }

    private List<String> uploadBannerImages(String vendorId, String eventId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }

        validateFiles(files);

        require(vendorId != null && vendorId.matches("[a-zA-Z0-9_-]+"), "Invalid vendorId");
        require(eventId != null && eventId.matches("[a-zA-Z0-9_-]+"), "Invalid eventId");

        String folderName = "vendors/" + vendorId + "/events/" + eventId + "/" + IMAGE_TYPE;
        MultipartFile[] imageFiles = files.toArray(new MultipartFile[0]);
        List<String> imageUrls = uploads.storeFiles(folderName, imageFiles);

        require(imageUrls != null && imageUrls.size() == files.size(), "Cloudinary image upload failed");
        return imageUrls;
    }

    private void validateFiles(List<MultipartFile> files) {
        require(files != null && !files.isEmpty(), "Files required");
        require(files.stream().allMatch(file -> file != null && !file.isEmpty()), "Empty file is not allowed");
    }

    private void validateEvent(Event event) {
        text(event.getEventName(), "eventName");
        text(event.getCategoryName(), "categoryName");
        require(event.getDurationMinutes() != null && event.getDurationMinutes() > 0, "Duration must be positive");
        require(event.getAgeLimit() == null || event.getAgeLimit() >= 0, "Invalid age limit");
        date(event.getEventDate());
        time(event.getEventTime());
        price(event.getEventPrice());
        event.setEventStatus(status(event.getEventStatus()));
    }

    private void deleteCloudinaryQuietly(String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        try {
            cloudinaryDelete.deleteFile(url);
        } catch (Exception ex) {
            logger.warn("Failed to delete Cloudinary event image {}: {}", url, ex.getMessage());
        }
    }
	
	  
  

    public static boolean isEventOnly(Event event) {
        if (event == null) {
            return false;
        }

        String id = event.getId() != null ? event.getId().trim().toUpperCase() : "";
        if (id.startsWith("CSDIN") || id.startsWith("DIN") ||
            id.startsWith("CSSTR") || id.startsWith("CSPLY") || id.startsWith("CSACT")) {
            return false;
        }

        String category = event.getCategoryName() != null ? event.getCategoryName().trim().toLowerCase() : "";
        if (category.contains("dining") || category.contains("restaurant") ||
            category.equals("stores") || category.equals("store") ||
            category.equals("play") ||
            category.equals("activities") || category.equals("activity")) {
            return false;
        }

        String subcategory = event.getSubcategoryName() != null ? event.getSubcategoryName().trim().toLowerCase() : "";
        if (subcategory.contains("dining") || subcategory.contains("restaurant") ||
            subcategory.equals("stores") || subcategory.equals("store") ||
            subcategory.equals("play") ||
            subcategory.equals("activities") || subcategory.equals("activity")) {
            return false;
        }

        String name = event.getEventName() != null ? event.getEventName().trim().toLowerCase() : "";
        if (name.contains("fine dining") || name.contains("buffet lunch") || name.contains("buffet dinner") || name.contains("candlelight dinner")) {
            return false;
        }

        return true;
    }

    private List<Event> filterPresentOrFutureEvents(List<Event> events) {
        if (events == null) {
            return List.of();
        }
        return events.stream()
                .filter(event -> event != null && isEventOnly(event) && CommonEventUtil.isPresentOrFutureDate(event.getEventDate()))
                .toList();
    }

    @Override
    public List<Event> getAllEvents() {
        return filterPresentOrFutureEvents(eventDao.getAllEvents());
    }

    @Override
    public List<CategoryResponse> getEventCategories(
            Double latitude, Double longitude, double radiusKm, String location) {
        if ((latitude == null) != (longitude == null)) {
            throw new IllegalArgumentException("Latitude and longitude must be provided together");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        if (latitude != null && longitude != null && radiusKm <= 0) {
            throw new IllegalArgumentException("Radius must be greater than 0");
        }

        List<Category> rawCategories = eventDao.getEventCategories();
        List<Category> allCategories = rawCategories != null ? rawCategories : List.of();
        if (allCategories.isEmpty()) {
            return List.of();
        }

        boolean hasLocationFilter = LocationUtil.isSpecificLocationFilter(location);
        List<Category> filtered;

        if (hasLocationFilter) {
            List<Event> matchingEvents = getAllEvents().stream()
                    .filter(ev -> matchesEventLocation(ev, location))
                    .toList();

            filtered = allCategories.stream()
                    .filter(cat -> {
                        String catLocation = cat.getLocation();
                        if (catLocation != null && !catLocation.isBlank()) {
                            return LocationUtil.matchesCityLocation(catLocation, location);
                        }
                        return matchesAnyEvent(cat, matchingEvents);
                    })
                    .toList();
        } else if (latitude != null && longitude != null) {
            List<Event> nearbyEvents = getAllEvents().stream()
                    .filter(ev -> ev.getLatitude() != null && ev.getLongitude() != null)
                    .filter(ev -> DistanceCalculator.calculateDistance(
                            latitude, longitude, ev.getLatitude(), ev.getLongitude()) <= radiusKm)
                    .toList();

            if (nearbyEvents.isEmpty()) {
                filtered = List.of();
            } else {
                filtered = allCategories.stream()
                        .filter(cat -> {
                            String catLocation = cat.getLocation();
                            if (catLocation != null && !catLocation.isBlank()) {
                                return nearbyEvents.stream()
                                        .anyMatch(ev -> matchesEventLocation(ev, catLocation));
                            }
                            return matchesAnyEvent(cat, nearbyEvents);
                        })
                        .toList();
            }
        } else {
            filtered = allCategories;
        }

        Map<String, Category> deduplicated = new LinkedHashMap<>();
        for (Category cat : filtered) {
            if (cat == null || cat.getCategoryName() == null || cat.getCategoryName().isBlank()) {
                continue;
            }
            String trimmedName = cat.getCategoryName().trim();
            if ("events".equalsIgnoreCase(trimmedName)) {
                continue;
            }
            String key = trimmedName.toLowerCase(Locale.ROOT);
            Category existing = deduplicated.get(key);
            if (existing == null || ((existing.getCategoryImage() == null || existing.getCategoryImage().isBlank())
                    && cat.getCategoryImage() != null && !cat.getCategoryImage().isBlank())) {
                deduplicated.put(key, cat);
            }
        }

        return new ArrayList<>(deduplicated.values()).stream()
                .map(cat -> new CategoryResponse(
                        cat.getCategoryId(),
                        cat.getCategoryName().trim(),
                        cat.getCategoryImage(),
                        cat.getLocation()))
                .toList();
    }

    private static boolean matchesEventLocation(Event event, String targetLocation) {
        if (event == null) {
            return false;
        }
        String eventLoc = event.getEventLocation();
        if (eventLoc != null && !eventLoc.isBlank()
                && LocationUtil.matchesCityLocation(eventLoc, targetLocation)) {
            return true;
        }
        String address = event.getAddress();
        return address != null && !address.isBlank()
                && LocationUtil.matchesCityLocation(address, targetLocation);
    }

    private static boolean matchesAnyEvent(Category category, List<Event> events) {
        if (category == null || events == null || events.isEmpty()) {
            return false;
        }
        String catId = category.getCategoryId() != null ? category.getCategoryId().trim() : "";
        String catName = category.getCategoryName() != null ? category.getCategoryName().trim() : "";

        return events.stream().anyMatch(ev -> {
            if (!catId.isEmpty() && catId.equalsIgnoreCase(
                    ev.getCategoryId() != null ? ev.getCategoryId().trim() : "")) {
                return true;
            }
            if (!catName.isEmpty()) {
                String evCat = ev.getCategoryName() != null ? ev.getCategoryName().trim() : "";
                String evSub = ev.getSubcategoryName() != null ? ev.getSubcategoryName().trim() : "";
                return catName.equalsIgnoreCase(evCat) || catName.equalsIgnoreCase(evSub);
            }
            return false;
        });
    }

    @Override
    public Event getEventById(String eventId) {
        Event event = eventDao.getEventById(eventId);
        if (event == null || !isEventOnly(event)) {
            return null;
        }
        commonEventUtil.incrementClickCount(eventId);
        return event;
    }

    @Override
    public List<Event> getEventsByCategory(String categoryId) {
        return filterPresentOrFutureEvents(eventDao.getEventsByCategory(categoryId));
    }

    @Override
    public List<Event> getEventsBySubcategory(String subcategoryId) {
        return filterPresentOrFutureEvents(eventDao.getEventsBySubcategory(subcategoryId));
    }

    @Override
    public List<Event> getEventsByLocation(String location) {
        return filterPresentOrFutureEvents(eventDao.getEventsByLocation(location));
    }

    @Override
    public List<Event> searchEventsByName(String name) {
        return filterPresentOrFutureEvents(eventDao.searchEventsByName(name));
    }

    @Override
    public List<Event> getEventsByDate(String fromDate, String toDate) {
        return filterPresentOrFutureEvents(eventDao.getEventsByDate(fromDate, toDate));
    }

    @Override
    public List<Event> getEventsByVendor(String vendorId) {
        return eventDao.getEventsByVendor(vendorId);
    }

    @Override
    public List<Event> getEventsByUser(String userId) {
        return eventDao.getEventsByUser(userId);
    }

    @Override
    public List<Event> getNearbyEvents(
            double latitude, double longitude, double radiusKm) {
        return filterPresentOrFutureEvents(eventDao.getNearbyEvents(latitude, longitude, radiusKm));
    }

    @Override
    public String createEvent(Event event) {
        return eventDao.createEvent(event);
    }

    @Override
    public String updateEvent(Event event) {
        return eventDao.updateEvent(event);
    }

    @Override
    public String deleteEvent(String eventId) {
        return eventDao.deleteEvent(eventId);
    }

    @Override
    public String updateEventStatus(String eventId, String status) {
        return eventDao.updateEventStatus(eventId, status);
    }

    @Override
    public String updateArtistDetails(String eventId, Event event) {
        return eventDao.updateArtistDetails(eventId, event);
    }

    @Override
    public String updateTicketMultipliers(
            String eventId,
            Double vipMultiplier,
            Double premiumMultiplier) {

        return eventDao.updateTicketMultipliers(
                eventId, vipMultiplier, premiumMultiplier);
    }
	
	@Override
    public List<EventResponseDto> getAllEvent() {

        List<Event> events = eventDao.getAllEvents();

        return events.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public EventResponseDto getEventsById(String eventId) {

        Event event = eventDao.getEventById(eventId);

        return convertToDto(event);
    }

    private EventResponseDto convertToDto(Event event) {

        EventResponseDto dto = new EventResponseDto();

        dto.setId(event.getId());
        dto.setEventName(event.getEventName());
        dto.setCategoryName(event.getCategoryName());
        dto.setEventLocation(event.getEventLocation());
        dto.setEventDate(event.getEventDate());
        dto.setEventTime(event.getEventTime());
//        dto.setEndTime(event.getEndTime());
        dto.setEventDescription(event.getEventDescription());
        dto.setEventImage(event.getEventImages());

        return dto;
    }

	

	
}
