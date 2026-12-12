
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.RequestDto;

@Component
public class AdminRequestRowMapper implements RowMapper<RequestDto> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    @Override
    public RequestDto mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        RequestDto dto = new RequestDto();

        dto.setRequestId(rs.getString("request_id"));
        dto.setUserId(rs.getString("user_id"));
        dto.setCustomerName(rs.getString("customer_name"));

        dto.setEventId(rs.getString("event_id"));
        dto.setEventName(rs.getString("event_name"));
        dto.setEventImage(rs.getString("event_image"));
        dto.setEventLocation(rs.getString("event_location"));

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setVendorName(rs.getString("vendor_name"));

        dto.setCategoryId(rs.getString("category_id"));
        dto.setCategoryName(rs.getString("category_name"));

        dto.setStatus(rs.getString("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            LocalDateTime createdAt = timestamp.toLocalDateTime();

            dto.setCreatedAt(formatCreatedAt(createdAt));
        }

        return dto;
    }

    private String formatCreatedAt(LocalDateTime createdAt) {

        LocalDateTime now = LocalDateTime.now();

        Duration duration = Duration.between(createdAt, now);

        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();

        String relativeTime;

        if (minutes < 1) {
            relativeTime = "Just now";
        } else if (minutes < 60) {
            relativeTime = minutes + " minutes ago";
        } else if (hours < 24) {
            relativeTime = hours + " hours ago";
        } else {
            relativeTime = days + " days ago";
        }

        if (createdAt.isAfter(now)) {
            relativeTime = "Upcoming";
        }

        String formattedDate = createdAt.format(DATE_FORMAT);

        return relativeTime + " " + formattedDate;
    }
}
