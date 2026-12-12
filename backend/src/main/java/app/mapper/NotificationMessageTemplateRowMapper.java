package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.NotificationMessageTemplate;

@Component
public class NotificationMessageTemplateRowMapper
        implements RowMapper<NotificationMessageTemplate> {

    @Override
    public NotificationMessageTemplate mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        NotificationMessageTemplate template =
                new NotificationMessageTemplate();

        template.setTemplateId(rs.getLong("template_id"));
        template.setTemplateName(rs.getString("template_name"));
        template.setChannel(rs.getString("channel"));
        template.setTriggerName(rs.getString("trigger_name"));
        template.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            template.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            template.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return template;
    }
}