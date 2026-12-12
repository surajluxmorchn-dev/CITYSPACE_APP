package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Activity;

@Component
public class ActivityRowMapper implements RowMapper<Activity> {

    @Override
    public Activity mapRow(ResultSet rs, int rowNum) throws SQLException {

        Activity activity = new Activity();

        activity.setId(rs.getString("id"));
        activity.setName(rs.getString("name"));
        activity.setCategory(rs.getString("category"));
        activity.setDescription(rs.getString("description"));
        activity.setVenue(rs.getString("venue"));
        activity.setLocation(rs.getString("location"));
        activity.setLocationType(rs.getString("location_type"));
        activity.setMeetingPoint(rs.getString("meeting_point"));
        activity.setVendorId(rs.getString("vendor_id"));

        activity.setPrice(rs.getBigDecimal("price"));

        if (rs.getDate("date") != null) {
            activity.setDate(rs.getDate("date").toLocalDate());
        }
        activity.setDay(rs.getString("day"));
        activity.setImage(rs.getString("image"));

        // Rating and reviews
        activity.setRating(rs.getBigDecimal("rating"));

        int reviewCount = rs.getInt("review_count");
        activity.setReviewCount(
                rs.wasNull() ? null : reviewCount);

        // Activity additional details
        activity.setTags(rs.getString("tags"));
        activity.setDistance(rs.getBigDecimal("distance"));
        activity.setDuration(rs.getString("duration"));
        activity.setMinParticipants(nullableInteger(rs, "min_participants"));
        activity.setMaxParticipants(nullableInteger(rs, "max_participants"));
        activity.setBadge(rs.getString("badge"));
        activity.setBadgeColor(rs.getString("badge_color"));

        activity.setDays(nullableInteger(rs, "days"));

        return activity;
    }

    private Integer nullableInteger(ResultSet rs, String columnName)
            throws SQLException {
        int value = rs.getInt(columnName);
        return rs.wasNull() ? null : value;
    }
}