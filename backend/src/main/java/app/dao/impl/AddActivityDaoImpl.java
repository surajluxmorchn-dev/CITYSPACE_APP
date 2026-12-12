
package app.dao.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AddActivityDao;
import app.dto.AddActivityRequest;
import app.dto.AddActivityResponse;
import app.mapper.AddActivityMapper;

@Repository
public class AddActivityDaoImpl implements AddActivityDao {

    private final JdbcTemplate jdbcTemplate;
    private final AddActivityMapper addActivityMapper;

    @Value("${activity.sequence.create}")
    private String createSequenceQuery;

    @Value("${activity.sequence.initialize}")
    private String initializeSequenceQuery;

    @Value("${activity.sequence.next}")
    private String nextSequenceQuery;

    @Value("${activity.sequence.current}")
    private String currentSequenceQuery;

    @Value("${activity.add.insert}")
    private String insertActivityQuery;

    @Value("${activity.add.get.by.id}")
    private String getActivityByIdQuery;

    @Value("${activity.add.get.by.vendor}")
    private String getActivitiesByVendorQuery;

    @Value("${activity.add.update}")
    private String updateActivityQuery;

    @Value("${activity.add.delete}")
    private String deleteActivityQuery;
    
   
    public AddActivityDaoImpl(
            JdbcTemplate jdbcTemplate,
            AddActivityMapper addActivityMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.addActivityMapper = addActivityMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddActivityResponse addActivity(AddActivityRequest request) {

        jdbcTemplate.execute(createSequenceQuery);
        jdbcTemplate.update(initializeSequenceQuery);
        jdbcTemplate.update(nextSequenceQuery);

        Integer sequence = jdbcTemplate.queryForObject(
                currentSequenceQuery, Integer.class);

        String activityId = String.format("CSACT%03d", sequence);

        String resolvedVenue = request.getVenue() != null ? request.getVenue() : "";
        String resolvedLocation = (request.getLocation() != null && !request.getLocation().isBlank())
                ? request.getLocation()
                : resolvedVenue;
        BigDecimal resolvedPrice = request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO;

        jdbcTemplate.update(
                insertActivityQuery,
                activityId,
                request.getVendorId(),
                request.getActivityTitle() != null ? request.getActivityTitle() : "",
                request.getCategory() != null ? request.getCategory() : "",
                request.getDescription() != null ? request.getDescription() : "",
                resolvedVenue,
                resolvedLocation,
                resolvedPrice,
                request.getDate(),
                request.getDay(),
                request.getImage() != null ? request.getImage() : "",
                request.getTags() != null ? request.getTags() : "",
                request.getDuration(),
                request.getMinParticipants(),
                request.getMaxParticipants(),
                request.getMeetingPoint() != null ? request.getMeetingPoint() : "",
                request.getLocationType() != null ? request.getLocationType() : ""
        );

        AddActivityResponse response = new AddActivityResponse();
        response.setActivityId(activityId);
        response.setVendorId(request.getVendorId());
        response.setActivityTitle(request.getActivityTitle());
        response.setCategory(request.getCategory());
        response.setMessage("Activity added successfully.");

        return response;
    }

    @Override
    public AddActivityResponse getActivityById(String activityId) {
        List<AddActivityResponse> results = jdbcTemplate.query(
                getActivityByIdQuery,
                addActivityMapper,
                activityId
        );

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity not found: " + activityId);
        }

        return results.get(0);
    }

    @Override
    public List<AddActivityResponse> getActivitiesByVendorId(String vendorId) {
        return jdbcTemplate.query(
                getActivitiesByVendorQuery,
                addActivityMapper,
                vendorId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddActivityResponse updateActivity(String activityId, AddActivityRequest request) {
        String resolvedVenue = request.getVenue() != null ? request.getVenue() : "";
        String resolvedLocation = (request.getLocation() != null && !request.getLocation().isBlank())
                ? request.getLocation()
                : resolvedVenue;
        BigDecimal resolvedPrice = request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO;

        int rowsAffected = jdbcTemplate.update(
                updateActivityQuery,
                request.getVendorId(),
                request.getActivityTitle() != null ? request.getActivityTitle() : "",
                request.getCategory() != null ? request.getCategory() : "",
                request.getDescription() != null ? request.getDescription() : "",
                resolvedVenue,
                resolvedLocation,
                resolvedPrice,
                request.getDate(),
                request.getDay(),
                request.getImage() != null ? request.getImage() : "",
                request.getTags() != null ? request.getTags() : "",
                request.getDuration(),
                request.getMinParticipants(),
                request.getMaxParticipants(),
                request.getMeetingPoint() != null ? request.getMeetingPoint() : "",
                request.getLocationType() != null ? request.getLocationType() : "",
                activityId
        );

        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Activity not found: " + activityId);
        }

        AddActivityResponse updated = getActivityById(activityId);
        updated.setMessage("Activity updated successfully.");
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteActivity(String activityId) {
        String[] childTables = {
                "activity_ticket_categories",
                "activity_slots",
                "activity_policies",
                "activity_offers",
                "activity_images",
                "activity_bookings"
        };
        for (String table : childTables) {
            Integer hasCol = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = 'activity_id'",
                    Integer.class,
                    table
            );
            if (hasCol != null && hasCol > 0) {
                jdbcTemplate.update("DELETE FROM " + table + " WHERE activity_id = ?", activityId);
            }
        }
        return jdbcTemplate.update(deleteActivityQuery, activityId) > 0;
    }
}
