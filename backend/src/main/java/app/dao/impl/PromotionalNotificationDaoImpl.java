package app.dao.impl;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.PromotionalNotificationDao;
import app.entity.PromotionalNotification;
import app.mapper.PromotionalNotificationMapper;

@Repository
public class PromotionalNotificationDaoImpl
        implements PromotionalNotificationDao {

    private final JdbcTemplate jdbcTemplate;
    private final PromotionalNotificationMapper mapper;

    @Value("${promotional.notification.getAll}")
    private String getAllSql;

    @Value("${promotional.notification.getById}")
    private String getByIdSql;

    @Value("${promotional.notification.insert}")
    private String insertSql;

    @Value("${promotional.notification.update}")
    private String updateSql;

    @Value("${promotional.notification.delete}")
    private String deleteSql;

    @Value("${promotional.notification.search}")
    private String searchSql;

    @Value("${promotional.notification.count.total}")
    private String totalCountSql;

    @Value("${promotional.notification.count.active}")
    private String activeCountSql;

    @Value("${promotional.notification.count.expired}")
    private String expiredCountSql;

    @Value("${promotional.notification.count.upcoming}")
    private String upcomingCountSql;

    public PromotionalNotificationDaoImpl(
            JdbcTemplate jdbcTemplate,
            PromotionalNotificationMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public List<PromotionalNotification> getAllPromotions() {
        return jdbcTemplate.query(getAllSql, mapper);
    }

    @Override
    public PromotionalNotification getPromotionById(Long id) {
        List<PromotionalNotification> result =
                jdbcTemplate.query(getByIdSql, mapper, id);

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public Long createPromotion(
            PromotionalNotification notification) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, notification.getCampaignName());
            ps.setString(2, notification.getTitle());
            ps.setString(3, notification.getDescription());
            ps.setString(4, notification.getPromotionCode());
            ps.setString(5, notification.getDiscountType());
            ps.setBigDecimal(6, notification.getDiscountValue());
            ps.setString(7, notification.getAudience());

            ps.setDate(8, notification.getStartDate() == null
                    ? null : Date.valueOf(notification.getStartDate()));

            ps.setDate(9, notification.getEndDate() == null
                    ? null : Date.valueOf(notification.getEndDate()));

            ps.setString(10, notification.getStatus());
            ps.setString(11, notification.getCity());
            ps.setString(12, notification.getRegion());
            ps.setString(13, notification.getState());

            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Failed to generate promotional notification ID");
        }

        return key.longValue();
    }

    @Override
    public boolean updatePromotion(
            Long id, PromotionalNotification notification) {

        int rows = jdbcTemplate.update(
                updateSql,
                notification.getCampaignName(),
                notification.getTitle(),
                notification.getDescription(),
                notification.getPromotionCode(),
                notification.getDiscountType(),
                notification.getDiscountValue(),
                notification.getAudience(),
                notification.getStartDate() == null
                        ? null : Date.valueOf(notification.getStartDate()),
                notification.getEndDate() == null
                        ? null : Date.valueOf(notification.getEndDate()),
                notification.getStatus(),
                notification.getCity(),
                notification.getRegion(),
                notification.getState(),
                id
        );

        // MySQL may report zero affected rows when values are unchanged.
        return rows > 0 || getPromotionById(id) != null;
    }

    @Override
    public boolean deletePromotion(Long id) {
        return jdbcTemplate.update(deleteSql, id) > 0;
    }

    @Override
    public List<PromotionalNotification> searchPromotions(
            String keyword,
            String audience,
            String status,
            String city) {

        return jdbcTemplate.query(
                searchSql,
                mapper,
                keyword, keyword, keyword, keyword,
                audience, audience,
                status, status,
                city, city
        );
    }

    @Override
    public int getTotalPromotions() {
        return jdbcTemplate.queryForObject(totalCountSql, Integer.class);
    }

    @Override
    public int getActivePromotions() {
        return jdbcTemplate.queryForObject(activeCountSql, Integer.class);
    }

    @Override
    public int getExpiredPromotions() {
        return jdbcTemplate.queryForObject(expiredCountSql, Integer.class);
    }

    @Override
    public int getUpcomingPromotions() {
        return jdbcTemplate.queryForObject(upcomingCountSql, Integer.class);
    }
}