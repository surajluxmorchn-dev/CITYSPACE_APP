package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.SmsNotificationDao;
import app.entity.SmsNotification;
import app.mapper.SmsNotificationMapper;

@Repository
public class SmsNotificationDaoImpl implements SmsNotificationDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SmsNotificationMapper rowMapper;

    @Value("${sms.notification.getAll}")
    private String getAllQuery;

    @Value("${sms.notification.getById}")
    private String getByIdQuery;

    @Value("${sms.notification.insert}")
    private String insertQuery;

    @Value("${sms.notification.update}")
    private String updateQuery;

    @Value("${sms.notification.delete}")
    private String deleteQuery;

    @Value("${sms.notification.search}")
    private String searchQuery;

    @Value("${sms.notification.count.total}")
    private String totalCountQuery;

    @Value("${sms.notification.count.active}")
    private String activeCountQuery;

    @Value("${sms.notification.count.inactive}")
    private String inactiveCountQuery;

    @Override
    public List<SmsNotification> getAllNotifications() {
        return jdbcTemplate.query(getAllQuery, rowMapper);
    }

    @Override
    public SmsNotification getNotificationById(Long id) {
        List<SmsNotification> results =
                jdbcTemplate.query(getByIdQuery, rowMapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public Long createNotification(SmsNotification notification) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update((PreparedStatementCreator) connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertQuery, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, notification.getCampaignName());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getAudience());
            ps.setString(4, notification.getTriggerType());

            if (notification.getScheduledAt() != null) {
                ps.setTimestamp(5, Timestamp.valueOf(notification.getScheduledAt()));
            } else {
                ps.setTimestamp(5, null);
            }

            ps.setInt(6, notification.getDeliveryCount());
            ps.setString(7, notification.getStatus());
            ps.setString(8, notification.getCity());
            ps.setString(9, notification.getRegion());
            ps.setString(10, notification.getState());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    @Override
    public int updateNotification(Long id, SmsNotification notification) {

        return jdbcTemplate.update(
                updateQuery,
                notification.getCampaignName(),
                notification.getMessage(),
                notification.getAudience(),
                notification.getTriggerType(),
                notification.getScheduledAt() == null
                        ? null : Timestamp.valueOf(notification.getScheduledAt()),
                notification.getDeliveryCount(),
                notification.getStatus(),
                notification.getCity(),
                notification.getRegion(),
                notification.getState(),
                id
        );
    }

    @Override
    public int deleteNotification(Long id) {
        return jdbcTemplate.update(deleteQuery, id);
    }

    @Override
    public List<SmsNotification> searchNotifications(
            String keyword, String audience, String status, String city) {

        return jdbcTemplate.query(
                searchQuery,
                rowMapper,
                keyword, keyword, keyword,
                audience, audience,
                status, status,
                city, city
        );
    }

    @Override
    public int getTotalNotifications() {
        return jdbcTemplate.queryForObject(totalCountQuery, Integer.class);
    }

    @Override
    public int getActiveNotifications() {
        return jdbcTemplate.queryForObject(activeCountQuery, Integer.class);
    }

    @Override
    public int getInactiveNotifications() {
        return jdbcTemplate.queryForObject(inactiveCountQuery, Integer.class);
    }
}