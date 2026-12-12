
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PushNotification;

@Component
public class PushNotificationRowMapper implements RowMapper<PushNotification> {

    @Override
    public PushNotification mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        PushNotification notification = new PushNotification();

        notification.setId(rs.getLong("id"));
        notification.setCampaignName(rs.getString("campaign_name"));
        notification.setDescription(rs.getString("description"));
        notification.setAudience(rs.getString("audience"));
        notification.setTriggerType(rs.getString("trigger_type"));

        if (rs.getTimestamp("scheduled_at") != null) {
            notification.setScheduledAt(
                rs.getTimestamp("scheduled_at").toLocalDateTime());
        }

        notification.setDeliveryCount(rs.getInt("delivery_count"));
        notification.setStatus(rs.getString("status"));
        notification.setCity(rs.getString("city"));
        notification.setRegion(rs.getString("region"));
        notification.setState(rs.getString("state"));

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
