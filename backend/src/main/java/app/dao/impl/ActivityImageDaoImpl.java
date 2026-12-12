
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.ActivityImageDao;
import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;
import app.mapper.ActivityImageMapper;

@Repository
public class ActivityImageDaoImpl implements ActivityImageDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityImageMapper activityImageMapper;

    @Value("${activity.image.check.activity}")
    private String checkActivitySql;

    @Value("${activity.image.insert}")
    private String insertImageSql;

    @Value("${activity.image.get.all}")
    private String getImagesSql;

    @Value("${activity.image.get.by.id}")
    private String getImageByIdSql;

    @Value("${activity.image.delete}")
    private String deleteImageSql;

    public ActivityImageDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityImageMapper activityImageMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityImageMapper = activityImageMapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS activity_images (
                  image_id bigint NOT NULL AUTO_INCREMENT,
                  activity_id varchar(36) NOT NULL,
                  image_url longtext NOT NULL,
                  created_at timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                  PRIMARY KEY (image_id),
                  KEY idx_activity_images_activity_id (activity_id),
                  CONSTRAINT fk_activity_images_activity FOREIGN KEY (activity_id) REFERENCES activities (id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                """);
    }

    @Override
    public ActivityImageResponse addImage(ActivityImageRequest request) {

        Integer activityCount = jdbcTemplate.queryForObject(
                checkActivitySql,
                Integer.class,
                request.getActivityId());

        if (activityCount == null || activityCount == 0) {
            throw new IllegalArgumentException(
                    "Activity not found: " + request.getActivityId());
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();

        PreparedStatementCreator statementCreator = connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    insertImageSql,
                    Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, request.getActivityId());
            ps.setString(2, request.getImageUrl());

            return ps;
        };

        jdbcTemplate.update(statementCreator, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException(
                    "Failed to generate activity image ID");
        }

        return getImageById(generatedId.longValue());
    }

    @Override
    public List<ActivityImageResponse> getImagesByActivityId(
            String activityId) {

        return jdbcTemplate.query(
                getImagesSql,
                activityImageMapper,
                activityId);
    }

    @Override
    public ActivityImageResponse getImageById(Long imageId) {

        List<ActivityImageResponse> images = jdbcTemplate.query(
                getImageByIdSql,
                activityImageMapper,
                imageId);

        return images.isEmpty() ? null : images.get(0);
    }

    @Override
    public boolean deleteImage(Long imageId) {

        int rowsAffected = jdbcTemplate.update(
                deleteImageSql,
                imageId);

        return rowsAffected > 0;
    }
}
