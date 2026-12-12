package app.dao.impl;

import java.sql.SQLException;
import java.util.List;
import com.fasterxml.jackson.core.JsonProcessingException;
import app.entity.*;
import app.dao.*;
import app.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import com.fasterxml.jackson.databind.ObjectMapper;
import app.util.SequentialIdGenerator;
import java.sql.ResultSet;

import org.springframework.jdbc.core.RowMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventDaoImpl implements EventDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;
	
	

    @Value("${events.individual.event.list}")
    private String eventListQuery;

    @Value("${events.individual.event.find}")
    private String eventFindQuery;

    @Value("${events.individual.event.lock}")
    private String eventLockQuery;

    @Value("${events.individual.event.add}")
    private String eventAddQuery;

    @Value("${events.individual.event.id.max}")
    private String eventIdMaxQuery;

    @Value("${events.individual.event.update}")
    private String eventUpdateQuery;

    @Value("${events.individual.event.artist.primary.sync}")
    private String primaryArtistSyncQuery;

    @Value("${events.individual.event.delete}")
    private String eventDeleteQuery;

    @Value("${events.individual.event.delete.lock}")
    private String eventDeleteLockQuery;

    @Value("${events.individual.event.delete.booking.count}")
    private String bookingCountQuery;

    @Value("${events.individual.event.delete.artist.paths}")
    private String artistPathsQuery;

    @Value("${events.individual.event.delete.photo.paths}")
    private String photoPathsQuery;

    @Value("${events.individual.event.delete.artists}")
    private String deleteArtistsQuery;

    @Value("${events.individual.event.delete.photos}")
    private String deletePhotosQuery;

    @Value("${events.individual.event.delete.guidelines}")
    private String deleteGuidelinesQuery;

    @Value("${events.individual.event.delete.offers}")
    private String deleteOffersQuery;
	
	 @Value("${event.getAllEvents}")
    private String getAllQuery;

    @Value("${event.getCategories}")
    private String categoriesQuery;

    @Value("${event.getEventById}")
    private String getByIdQuery;

    @Value("${event.getByCategory}")
    private String categoryQuery;

    @Value("${event.getBySubcategory}")
    private String subcategoryQuery;

    @Value("${event.getByLocation}")
    private String locationQuery;

    @Value("${event.searchByName}")
    private String searchQuery;

    @Value("${event.getByDate}")
    private String dateQuery;

    @Value("${event.getByVendor}")
    private String vendorQuery;

    @Value("${event.getByUser}")
    private String userQuery;

    @Value("${event.getNearby}")
    private String nearbyQuery;

    @Value("${event.create}")
    private String createQuery;

    @Value("${event.update}")
    private String updateQuery;

    @Value("${event.updateStatus}")
    private String statusQuery;

    @Value("${event.updateArtistDetails}")
    private String artistDetailsQuery;

    @Value("${event.updateTicketMultipliers}")
    private String ticketMultipliersQuery;

    @Value("${event.delete}")
    private String deleteQuery;

    @Value("${events.individual.event.delete.slots}")
    private String deleteSlotsQuery;

    @Value("${events.individual.event.delete.tickets}")
    private String deleteTicketsQuery;
private final RowMapper<Event> rowMapper = new RowMapper<Event>() {
        @Override
        public Event mapRow(ResultSet rs, int rowNum)
                throws SQLException {
            Event e = new Event();

            String eventId = rs.getString("id");
            e.setId(eventId);
            e.setVendorId(rs.getString("vendor_id"));
            e.setUserId(rs.getString("user_id"));
            e.setEventName(rs.getString("event_name"));
            e.setEventDate(rs.getString("event_date"));
            e.setEventLocation(rs.getString("event_location"));
            e.setEventDescription(rs.getString("event_description"));

            String rawImages = rs.getString("event_images");

            if (rawImages != null && !rawImages.isBlank()) {
                String trimmedImages = rawImages.trim();

                if (trimmedImages.startsWith("[")) {
                    try {
                        List<String> parsedImages = objectMapper.readValue(
                            trimmedImages,
                            new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {}
                        );
                        e.setEventImages(parsedImages);
                    } catch (Exception ex) {
                        e.setEventImages(
                            java.util.Collections.singletonList(trimmedImages)
                        );
                    }
                } else {
                    e.setEventImages(
                        java.util.Collections.singletonList(trimmedImages)
                    );
                }
            } else {
                e.setEventImages(java.util.Collections.emptyList());
            }
            e.setEventStatus(rs.getString("event_status"));

            double ratingVal = rs.getDouble("rating");
            e.setRating(rs.wasNull() ? null : ratingVal);

            e.setEventPrice(rs.getBigDecimal("event_price"));

            double latVal = rs.getDouble("latitude");
            e.setLatitude(rs.wasNull() ? null : latVal);

            double lonVal = rs.getDouble("longitude");
            e.setLongitude(rs.wasNull() ? null : lonVal);

            e.setCategoryId(rs.getString("category_id"));
            e.setCategoryName(rs.getString("category_name"));

            // These columns must exist in your event table.
            try {
                e.setEventTime(rs.getString("event_time"));
                e.setSubcategoryId(rs.getString("subcategory_id"));
                e.setSubcategoryName(rs.getString("subcategory_name"));
                e.setArtistName(rs.getString("artist_name"));
                e.setArtistBio(rs.getString("artist_bio"));
                e.setArtistImage(rs.getString("artist_image"));
                e.setArtistHighlights(rs.getString("artist_highlights"));

                double vip = rs.getDouble("vip_multiplier");
                if (!rs.wasNull()) e.setVipMultiplier(vip);

                double premium = rs.getDouble("premium_multiplier");
                if (!rs.wasNull()) e.setPremiumMultiplier(premium);

                e.setDurationMinutes(rs.getObject("duration_minutes", Integer.class));
                e.setAgeLimit(rs.getObject("age_limit", Integer.class));
                } catch (SQLException ignored) {
                // Optional columns can be mapped after schema verification.
            }

            try {
                e.setVenueName(rs.getString("venue_name"));
            } catch (SQLException ignored) {}
            try {
                e.setAddress(rs.getString("address"));
            } catch (SQLException ignored) {}
            try {
                e.setOrganizer(rs.getString("organizer"));
            } catch (SQLException ignored) {}


            return e;
        }
    };

    @Override
    public List<Event> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventListQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId, eventId);
    }

    @Override
    public Event findById(String vendorId, String eventId) {
        return jdbcTemplate.query(eventFindQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Event lockEvent(String vendorId, String eventId) {
        return jdbcTemplate.query(eventLockQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextEventId() {
        return sequentialIdGenerator.nextId("CSEVT", eventIdMaxQuery);
    }

    private String eventImagesJson(Event event) {
        try {
            return objectMapper.writeValueAsString(
                    event.getEventImages() == null ? List.of() : event.getEventImages());
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event images", exception);
        }
    }

    @Override
    @Transactional
    public int add(String vendorId, Event event) {
        return jdbcTemplate.update(
                eventAddQuery,
                event.getId(),
                vendorId,
                event.getUserId(),
                event.getEventName(),
                event.getEventDate(),
                event.getEventLocation(),
                event.getEventDescription(),
                eventImagesJson(event),
                event.getEventTime(),
                event.getEventStatus(),
                event.getEventPrice(),
                event.getLatitude(),
                event.getPhoneNo(),
                event.getLongitude(),
                event.getCategoryId(),
                event.getCategoryName(),
                event.getSubcategoryId(),
                event.getSubcategoryName(),
                event.getArtistName(),
                event.getArtistBio(),
                event.getArtistImage(),
                event.getArtistHighlights(),
                event.getVipMultiplier(),
                event.getPremiumMultiplier(),
                event.getDurationMinutes(),
                event.getAgeLimit(),
                event.getOrganizer(),
                event.getVenueName(),
                event.getAddress(),
                vendorId,
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, Event event) {
        return jdbcTemplate.update(
                eventUpdateQuery,
                event.getEventName(),
                event.getEventDate(),
                event.getEventLocation(),
                event.getEventDescription(),
                eventImagesJson(event),
                event.getEventTime(),
                event.getEventStatus(),
                event.getEventPrice(),
                event.getLatitude(),
                event.getPhoneNo(),
                event.getLongitude(),
                event.getCategoryId(),
                event.getCategoryName(),
                event.getSubcategoryId(),
                event.getSubcategoryName(),
                event.getDurationMinutes(),
                event.getAgeLimit(),
                event.getOrganizer(),
                event.getVenueName(),
                event.getAddress(),
                vendorId,
                event.getId(),
                vendorId,
                event.getId()
        );
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int syncPrimaryArtist(String vendorId, String eventId) {
        return jdbcTemplate.update(primaryArtistSyncQuery, eventId, vendorId, eventId, vendorId);
    }


@Override
@Transactional
public int delete(String vendorId, String eventId) {

    return jdbcTemplate.update(
    		eventDeleteQuery,
            vendorId,
            eventId
    );
}

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Event lockEventForDelete(String vendorId, String eventId) {
        return jdbcTemplate.query(eventDeleteLockQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId)
                .stream().findFirst().orElse(null);
    }

    @Override
    public long countEventBookings(String vendorId, String eventId) {
        Long count = jdbcTemplate.queryForObject(bookingCountQuery, Long.class, vendorId, eventId);
        return count == null ? 0L : count;
    }

    @Override
    public List<String> findArtistImagePaths(String vendorId, String eventId) {
        return jdbcTemplate.queryForList(artistPathsQuery, String.class, vendorId, eventId);
    }

    @Override
    public List<String> findPhotoPaths(String vendorId, String eventId) {
        return jdbcTemplate.queryForList(photoPathsQuery, String.class, vendorId, eventId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteEventChildren(String vendorId, String eventId) {
        jdbcTemplate.update(deleteArtistsQuery, vendorId, eventId);
        jdbcTemplate.update(deletePhotosQuery, vendorId, eventId);
        jdbcTemplate.update(deleteGuidelinesQuery, vendorId, eventId);
        jdbcTemplate.update(deleteOffersQuery, vendorId, eventId);
        jdbcTemplate.update(deleteSlotsQuery, vendorId, eventId);
        jdbcTemplate.update(deleteTicketsQuery, vendorId, eventId);
    }
	
	@Override
    public Event getEventById(String eventId) {
        List<Event> list = jdbcTemplate.query(
                getByIdQuery, rowMapper, eventId);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Event> getEventsByCategory(String categoryId) {
        return jdbcTemplate.query(categoryQuery, rowMapper, categoryId);
    }

    @Override
    public List<Event> getEventsBySubcategory(String subcategoryId) {
        return jdbcTemplate.query(
                subcategoryQuery, rowMapper, subcategoryId);
    }

    @Override
    public List<Event> getEventsByLocation(String location) {
        return jdbcTemplate.query(locationQuery, rowMapper, location);
    }

    @Override
    public List<Event> searchEventsByName(String name) {
        return jdbcTemplate.query(
                searchQuery, rowMapper, "%" + name + "%");
    }

    @Override
    public List<Event> getEventsByDate(
            String fromDate, String toDate) {
        return jdbcTemplate.query(
                dateQuery, rowMapper, fromDate, toDate);
    }

    @Override
    public List<Event> getEventsByVendor(String vendorId) {
        return jdbcTemplate.query(vendorQuery, rowMapper, vendorId);
    }

    @Override
    public List<Event> getEventsByUser(String userId) {
        return jdbcTemplate.query(userQuery, rowMapper, userId);
    }


    @Override
    public List<Event> getNearbyEvents(
        double latitude, double longitude, double radiusKm) {

    return jdbcTemplate.query(
            nearbyQuery,
            rowMapper,
            latitude,
            longitude,
            latitude,
            radiusKm
    		);
    }


    @Override
    public String createEvent(Event e) {
        int result = jdbcTemplate.update(
                createQuery,
                e.getId(),
                e.getVendorId(),
                e.getUserId(),
                e.getEventName(),
                e.getEventDate(),
                e.getEventLocation(),
                e.getEventDescription(),
                e.getEventImages(),
                e.getEventStatus(),
                e.getRating(),
                e.getEventPrice(),
                e.getLatitude(),
                e.getLongitude(),
                e.getCategoryId(),
                e.getCategoryName(),
                e.getSubcategoryId(),
                e.getSubcategoryName(),
                e.getCreatedBy()
        );

        return result > 0 ? "Event created successfully"
                          : "Event creation failed";
    }

    @Override
    public String updateEvent(Event e) {
        int result = jdbcTemplate.update(
                updateQuery,
                e.getVendorId(),
                e.getUserId(),
                e.getEventName(),
                e.getEventDate(),
                e.getEventLocation(),
                e.getEventDescription(),
                e.getEventImages(),
                e.getEventStatus(),
                e.getRating(),
                e.getEventPrice(),
                e.getLatitude(),
                e.getLongitude(),
                e.getCategoryId(),
                e.getCategoryName(),
                e.getSubcategoryId(),
                e.getSubcategoryName(),
                e.getUpdatedBy(),
                e.getId()
        );

        return result > 0 ? "Event updated successfully"
                          : "Event not found";
    }

    @Override
    public String updateEventStatus(String eventId, String status) {
        int result = jdbcTemplate.update(statusQuery, status, eventId);
        return result > 0 ? "Event status updated successfully"
                          : "Event not found";
    }

    @Override
    public String updateArtistDetails(String eventId, Event e) {
        int result = jdbcTemplate.update(
                artistDetailsQuery,
                e.getArtistName(),
                e.getArtistBio(),
                e.getArtistImage(),
                e.getArtistHighlights(),
                e.getUpdatedBy(),
                eventId
        );

        return result > 0 ? "Artist details updated successfully"
                          : "Event not found";
    }

    @Override
    public String updateTicketMultipliers(
            String eventId, Double vipMultiplier,
            Double premiumMultiplier) {
        int result = jdbcTemplate.update(
                ticketMultipliersQuery,
                vipMultiplier, premiumMultiplier, eventId);
        return result > 0 ? "Ticket multipliers updated successfully"
                          : "Event not found";
    }

    @Override
    public String deleteEvent(String eventId) {
        int result = jdbcTemplate.update(deleteQuery, eventId);
        return result > 0 ? "Event deleted successfully" : "Event not found";
    }
	
	
    @Override
    public List<Event> getAllEvents() {
        return jdbcTemplate.query(getAllQuery, rowMapper);
    }

    @Override
    public List<Category> getEventCategories() {

        return jdbcTemplate.query(categoriesQuery, (rs, rowNum) -> {

            Category category = new Category();

            category.setCategoryId(rs.getString("category_id"));
            category.setParentCategory(rs.getString("parent_category"));
            category.setCategoryName(rs.getString("category_name"));
            category.setCategoryImage(rs.getString("category_image"));
            category.setLocation(rs.getString("location"));
            category.setStatus(rs.getString("status"));

            return category;
        });
    }

	
}