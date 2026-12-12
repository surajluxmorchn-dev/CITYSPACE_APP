
package app.dao.impl;

import java.sql.Time;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityWorkingHoursDao;
import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;
import app.mapper.ActivityWorkingHoursMapper;

@Repository
public class ActivityWorkingHoursDaoImpl
        implements ActivityWorkingHoursDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityWorkingHoursMapper mapper;

    @Value("${activity.working.hours.check.activity}")
    private String checkActivityQuery;

    @Value("${activity.working.hours.upsert}")
    private String upsertQuery;

    @Value("${activity.working.hours.get}")
    private String getQuery;

    public ActivityWorkingHoursDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityWorkingHoursMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS activity_working_hours (
                  working_hours_id BIGINT NOT NULL AUTO_INCREMENT,
                  activity_id VARCHAR(36) NOT NULL,
                  day_of_week VARCHAR(10) NOT NULL,
                  open_time TIME NULL,
                  close_time TIME NULL,
                  closed BOOLEAN NOT NULL DEFAULT FALSE,
                  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (working_hours_id),
                  UNIQUE KEY uq_activity_working_hours_day (activity_id, day_of_week),
                  CONSTRAINT fk_activity_working_hours_activity FOREIGN KEY (activity_id) REFERENCES activities (id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                """);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityWorkingHoursResponse> saveWorkingHours(
            String activityId,
            List<ActivityWorkingHoursRequest> requests) {

        Integer activityCount = jdbcTemplate.queryForObject(
                checkActivityQuery,
                Integer.class,
                activityId);

        if (activityCount == null || activityCount == 0) {
            throw new IllegalArgumentException(
                    "Activity not found: " + activityId);
        }

        for (ActivityWorkingHoursRequest request : requests) {

            Time openTime = request.isClosed()
                    ? null : Time.valueOf(request.getOpenTime());

            Time closeTime = request.isClosed()
                    ? null : Time.valueOf(request.getCloseTime());

            jdbcTemplate.update(
                    upsertQuery,
                    activityId,
                    request.getDayOfWeek(),
                    openTime,
                    closeTime,
                    request.isClosed());
        }

        return getWorkingHours(activityId);
    }

    @Override
    public List<ActivityWorkingHoursResponse> getWorkingHours(
            String activityId) {

        return jdbcTemplate.query(
                getQuery,
                mapper,
                activityId);
    }
}
