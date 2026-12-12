
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.PushNotificationDao;
import app.entity.PushNotification;
import app.mapper.PushNotificationRowMapper;

@Repository
public class PushNotificationDaoImpl implements PushNotificationDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PushNotificationRowMapper rowMapper;

    // SELECT QUERIES

    @Value("${push.notification.getAll}")
    private String getAllQuery;

    @Value("${push.notification.getById}")
    private String getByIdQuery;

    // INSERT QUERY

    @Value("${push.notification.insert}")
    private String insertQuery;

    // UPDATE QUERY

    @Value("${push.notification.update}")
    private String updateQuery;

    // DELETE QUERY

    @Value("${push.notification.delete}")
    private String deleteQuery;

    // SEARCH QUERY

    @Value("${push.notification.search}")
    private String searchQuery;

    // STATISTICS QUERIES

    @Value("${push.notification.count.total}")
    private String totalCountQuery;

    @Value("${push.notification.count.sent}")
    private String sentCountQuery;

    @Value("${push.notification.count.scheduled}")
    private String scheduledCountQuery;

    @Value("${push.notification.count.active}")
    private String activeCountQuery;


    // GET ALL NOTIFICATIONS

    @Override
    public List<PushNotification> getAllNotifications() {

        return jdbcTemplate.query(getAllQuery, rowMapper);
    }


    // GET NOTIFICATION BY ID

    @Override
    public PushNotification getNotificationById(Long id) {

        List<PushNotification> notifications =
                jdbcTemplate.query(getByIdQuery, rowMapper, id);

        return notifications.isEmpty() ? null : notifications.get(0);
    }


    // CREATE NOTIFICATION

    @Override
    public Long createNotification(PushNotification notification) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertQuery,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, notification.getCampaignName());
            ps.setString(2, notification.getDescription());
            ps.setString(3, notification.getAudience());
            ps.setString(4, notification.getTriggerType());

            if (notification.getScheduledAt() != null) {
                ps.setTimestamp(
                        5,
                        Timestamp.valueOf(notification.getScheduledAt())
                );
            } else {
                ps.setTimestamp(5, null);
            }

            ps.setString(6, notification.getStatus());
            ps.setString(7, notification.getCity());
            ps.setString(8, notification.getRegion());
            ps.setString(9, notification.getState());

            return ps;

        }, keyHolder);

        return keyHolder.getKey() != null
                ? keyHolder.getKey().longValue()
                : null;
    }


    // UPDATE NOTIFICATION

    @Override
    public int updateNotification(
            Long id,
            PushNotification notification) {

        return jdbcTemplate.update(
                updateQuery,
                notification.getCampaignName(),
                notification.getDescription(),
                notification.getAudience(),
                notification.getTriggerType(),
                notification.getScheduledAt() != null
                        ? Timestamp.valueOf(notification.getScheduledAt())
                        : null,
                notification.getStatus(),
                notification.getCity(),
                notification.getRegion(),
                notification.getState(),
                id
        );
    }


    // DELETE NOTIFICATION

    @Override
    public int deleteNotification(Long id) {

        return jdbcTemplate.update(deleteQuery, id);
    }


    // SEARCH AND FILTER NOTIFICATIONS

    @Override
    public List<PushNotification> searchNotifications(
            String keyword,
            String status,
            String region,
            String state) {

        String searchKeyword =
                keyword == null ? "" : keyword;

        return jdbcTemplate.query(
                searchQuery,
                rowMapper,
                searchKeyword,
                searchKeyword,
                searchKeyword,
                status,
                status,
                region,
                region,
                state,
                state
        );
    }


    // TOTAL NOTIFICATIONS COUNT

    @Override
    public int getTotalNotifications() {

        Integer count = jdbcTemplate.queryForObject(
                totalCountQuery,
                Integer.class
        );

        return count != null ? count : 0;
    }


    // SENT NOTIFICATIONS COUNT

    @Override
    public int getSentNotifications() {

        Integer count = jdbcTemplate.queryForObject(
                sentCountQuery,
                Integer.class
        );

        return count != null ? count : 0;
    }


    // SCHEDULED NOTIFICATIONS COUNT

    @Override
    public int getScheduledNotifications() {

        Integer count = jdbcTemplate.queryForObject(
                scheduledCountQuery,
                Integer.class
        );

        return count != null ? count : 0;
    }


    // ACTIVE NOTIFICATIONS COUNT

    @Override
    public int getActiveNotifications() {

        Integer count = jdbcTemplate.queryForObject(
                activeCountQuery,
                Integer.class
        );

        return count != null ? count : 0;
    }
}
