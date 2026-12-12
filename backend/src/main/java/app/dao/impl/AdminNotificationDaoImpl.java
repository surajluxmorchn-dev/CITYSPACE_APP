
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.springframework.core.env.Environment;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.AdminNotificationDao;
import app.entity.AdminNotification;
import app.mapper.AdminNotificationRowMapper;

@Repository
public class AdminNotificationDaoImpl implements AdminNotificationDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;
    private final AdminNotificationRowMapper rowMapper;

    public AdminNotificationDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment,
            AdminNotificationRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminNotification> getAllNotifications(
            String status,
            String targetAudience,
            String regionId,
            String notificationType,
            String keyword) {

        String sql = environment.getRequiredProperty("notification.get.all");

        return jdbcTemplate.query(
                sql,
                rowMapper,
                status, status,
                targetAudience, targetAudience,
                regionId, regionId,
                notificationType, notificationType,
                keyword, keyword, keyword
        );
    }

    @Override
    public Optional<AdminNotification> getNotificationById(Long id) {

        String sql = environment.getRequiredProperty(
                "notification.get.by.id");

        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject(sql, rowMapper, id));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public AdminNotification saveNotification(
            AdminNotification notification) {

        String sql = environment.getRequiredProperty(
                "notification.insert");

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, notification.getTitle());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getTargetAudience());
            ps.setString(4, notification.getRegionId());
            ps.setString(5, notification.getNotificationType());
            ps.setString(6, notification.getStatus());

            if (notification.getScheduledAt() != null) {
                ps.setTimestamp(7,
                        Timestamp.valueOf(notification.getScheduledAt()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            // Added media URL
            ps.setString(8, notification.getMediaUrl());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() != null) {
            notification.setId(keyHolder.getKey().longValue());
        }

        return getNotificationById(notification.getId())
                .orElse(notification);
    }

    @Override
    public AdminNotification updateNotification(
            AdminNotification notification) {

        String sql = environment.getRequiredProperty(
                "notification.update");

        jdbcTemplate.update(
                sql,
                notification.getTitle(),
                notification.getMessage(),
                notification.getTargetAudience(),
                notification.getRegionId(),
                notification.getNotificationType(),
                notification.getStatus(),
                notification.getScheduledAt() != null
                        ? Timestamp.valueOf(notification.getScheduledAt())
                        : null,

                // Added media URL
                notification.getMediaUrl(),

                notification.getId()
        );

        return getNotificationById(notification.getId())
                .orElse(notification);
    }

    @Override
    public void deleteNotification(Long id) {

        String sql = environment.getRequiredProperty(
                "notification.delete");

        jdbcTemplate.update(sql, id);
    }

    @Override
    public void updateNotificationStatus(Long id, String status) {

        String sql = environment.getRequiredProperty(
                "notification.update.status");

        jdbcTemplate.update(sql, status, status, id);
    }
}
