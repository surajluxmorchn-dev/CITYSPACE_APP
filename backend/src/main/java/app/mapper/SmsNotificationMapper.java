package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.SmsNotification;

@Component
public class SmsNotificationMapper implements RowMapper<SmsNotification> {

    @Override
    public SmsNotification mapRow(ResultSet rs, int rowNum) throws SQLException {

        SmsNotification notification = new SmsNotification();

        notification.setId(rs.getLong("id"));
        notification.setCampaignName(rs.getString("campaign_name"));
        notification.setMessage(rs.getString("message"));
        notification.setAudience(rs.getString("audience"));
        notification.setTriggerType(rs.getString("trigger_type"));

        Timestamp scheduledAt = rs.getTimestamp("scheduled_at");
        if (scheduledAt != null) {
            notification.setScheduledAt(scheduledAt.toLocalDateTime());
        }

        notification.setDeliveryCount(rs.getInt("delivery_count"));
        notification.setStatus(rs.getString("status"));
        notification.setCity(rs.getString("city"));
        notification.setRegion(rs.getString("region"));
        notification.setState(rs.getString("state"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            notification.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return notification;
    }
}