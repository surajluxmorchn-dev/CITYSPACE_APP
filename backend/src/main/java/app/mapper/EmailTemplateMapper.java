package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.EmailTemplate;

@Component
public class EmailTemplateMapper implements RowMapper<EmailTemplate> {

    @Override
    public EmailTemplate mapRow(ResultSet rs, int rowNum) throws SQLException {

        EmailTemplate template = new EmailTemplate();

        template.setId(rs.getLong("id"));
        template.setTemplateName(rs.getString("template_name"));
        template.setSubject(rs.getString("subject"));
        template.setDescription(rs.getString("description"));
        template.setEmailBody(rs.getString("email_body"));
        template.setCategory(rs.getString("category"));
        template.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            template.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            template.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return template;
    }
}