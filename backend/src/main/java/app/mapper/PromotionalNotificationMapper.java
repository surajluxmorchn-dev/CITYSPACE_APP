package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PromotionalNotification;

@Component
public class PromotionalNotificationMapper
        implements RowMapper<PromotionalNotification> {

    @Override
    public PromotionalNotification mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        PromotionalNotification notification =
                new PromotionalNotification();

        notification.setId(rs.getLong("id"));
        notification.setCampaignName(rs.getString("campaign_name"));
        notification.setTitle(rs.getString("title"));
        notification.setDescription(rs.getString("description"));
        notification.setPromotionCode(rs.getString("promotion_code"));
        notification.setDiscountType(rs.getString("discount_type"));
        notification.setDiscountValue(rs.getBigDecimal("discount_value"));
        notification.setAudience(rs.getString("audience"));

        if (rs.getDate("start_date") != null) {
            notification.setStartDate(
                    rs.getDate("start_date").toLocalDate());
        }

        if (rs.getDate("end_date") != null) {
            notification.setEndDate(
                    rs.getDate("end_date").toLocalDate());
        }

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