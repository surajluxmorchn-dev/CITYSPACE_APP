package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.NotificationMessageTemplateDao;
import app.entity.NotificationMessageTemplate;
import app.mapper.NotificationMessageTemplateRowMapper;

@Repository
public class NotificationMessageTemplateDaoImpl
        implements NotificationMessageTemplateDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NotificationMessageTemplateRowMapper rowMapper;

    @Value("${notificationMessageTemplate.getAll}")
    private String getAllTemplatesQuery;

    @Value("${notificationMessageTemplate.getById}")
    private String getTemplateByIdQuery;

    @Value("${notificationMessageTemplate.insert}")
    private String insertTemplateQuery;

    @Value("${notificationMessageTemplate.update}")
    private String updateTemplateQuery;

    // Fetch all message templates
    @Override
    public List<NotificationMessageTemplate> getAllTemplates() {

        return jdbcTemplate.query(
                getAllTemplatesQuery,
                rowMapper
        );
    }

    // Fetch message template by ID
    @Override
    public NotificationMessageTemplate getTemplateById(Long templateId) {

        try {
            return jdbcTemplate.queryForObject(
                    getTemplateByIdQuery,
                    rowMapper,
                    templateId
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Insert a new message template and return generated ID
    @Override
    public Long insertTemplate(NotificationMessageTemplate template) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertTemplateQuery,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, template.getTemplateName());
            ps.setString(2, template.getChannel());
            ps.setString(3, template.getTriggerName());
            ps.setString(4, template.getStatus());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() == null) {
            return null;
        }

        return keyHolder.getKey().longValue();
    }

    // Update an existing message template
    @Override
    public int updateTemplate(NotificationMessageTemplate template) {

        return jdbcTemplate.update(
                updateTemplateQuery,
                template.getTemplateName(),
                template.getChannel(),
                template.getTriggerName(),
                template.getStatus(),
                template.getTemplateId()
        );
    }
}