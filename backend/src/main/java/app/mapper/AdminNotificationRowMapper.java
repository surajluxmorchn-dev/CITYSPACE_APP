package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.AdminNotification;

@Component
public class AdminNotificationRowMapper
        implements RowMapper<AdminNotification> {

    @Override
    public AdminNotification mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        AdminNotification notification = new AdminNotification();

        notification.setId(rs.getLong("id"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        notification.setTargetAudience(rs.getString("target_audience"));
        notification.setRegionId(rs.getString("region_id"));
        notification.setNotificationType(rs.getString("notification_type"));
        notification.setStatus(rs.getString("status"));
        notification.setMediaUrl(rs.getString("media_url"));
        if (rs.getTimestamp("scheduled_at") != null) {
            notification.setScheduledAt(
                    rs.getTimestamp("scheduled_at").toLocalDateTime());
        }

        if (rs.getTimestamp("sent_at") != null) {
            notification.setSentAt(
                    rs.getTimestamp("sent_at").toLocalDateTime());
        }

        if (rs.getTimestamp("created_at") != null) {
            notification.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            notification.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return notification;
    }
}