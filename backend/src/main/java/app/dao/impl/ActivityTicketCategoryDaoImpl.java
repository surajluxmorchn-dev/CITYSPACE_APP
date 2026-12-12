package app.dao.impl;

import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivityTicketCategoryDao;
import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;
import app.mapper.ActivityTicketCategoryMapper;

@Repository
public class ActivityTicketCategoryDaoImpl
        implements ActivityTicketCategoryDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityTicketCategoryMapper mapper;

    @Value("${activity.ticket.category.get.all}")
    private String getAllQuery;

    @Value("${activity.ticket.category.get.by.activity}")
    private String getByActivityQuery;

    @Value("${activity.ticket.category.get.by.id}")
    private String getByIdQuery;

    @Value("${activity.ticket.category.create}")
    private String createQuery;

    @Value("${activity.ticket.category.update}")
    private String updateQuery;

    @Value("${activity.ticket.category.delete}")
    private String deleteQuery;

    public ActivityTicketCategoryDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityTicketCategoryMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS activity_ticket_categories (
                  id varchar(36) NOT NULL,
                  activity_id varchar(36) NOT NULL,
                  tier varchar(100) NOT NULL,
                  price decimal(10,2) NOT NULL DEFAULT '0.00',
                  capacity int NOT NULL DEFAULT '0',
                  available_capacity int NOT NULL DEFAULT '0',
                  perks text,
                  created_at timestamp NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  PRIMARY KEY (id),
                  KEY idx_atc_activity_id (activity_id),
                  CONSTRAINT fk_atc_activity FOREIGN KEY (activity_id) REFERENCES activities (id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                """);
        Integer hasAvailableCapacity = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() " +
                "AND table_name = 'activity_ticket_categories' " +
                "AND column_name = 'available_capacity'",
                Integer.class);
        if (hasAvailableCapacity == null || hasAvailableCapacity == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE activity_ticket_categories " +
                    "ADD COLUMN available_capacity int NULL");
        }
        jdbcTemplate.execute(
                "UPDATE activity_ticket_categories " +
                "SET available_capacity = capacity WHERE available_capacity IS NULL");
        jdbcTemplate.execute(
                "ALTER TABLE activity_ticket_categories " +
                "MODIFY available_capacity int NOT NULL DEFAULT '0'");
    }

    @Override
    public List<ActivityTicketCategoryResponse> getAllTicketCategories() {

        return jdbcTemplate.query(getAllQuery, mapper);
    }

    @Override
    public List<ActivityTicketCategoryResponse>
            getTicketCategoriesByActivityId(String activityId) {

        return jdbcTemplate.query(
                getByActivityQuery, mapper, activityId);
    }

    @Override
    public ActivityTicketCategoryResponse getTicketCategoryById(String id) {

        List<ActivityTicketCategoryResponse> results =
                jdbcTemplate.query(getByIdQuery, mapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public void createTicketCategory(
            String id, ActivityTicketCategoryRequest request) {

        jdbcTemplate.update(
                createQuery,
                id,
                request.getActivityId(),
                request.getTier(),
                request.getPrice(),
                request.getCapacity(),
                request.getCapacity(),
                request.getPerks()
        );
    }

    @Override
    public boolean updateTicketCategory(
            String id, ActivityTicketCategoryRequest request) {

        return jdbcTemplate.update(
                updateQuery,
                request.getActivityId(),
                request.getTier(),
                request.getPrice(),
                request.getCapacity(),
                request.getCapacity(),
                request.getPerks(),
                id
        ) > 0;
    }

    @Override
    public boolean deleteTicketCategory(String id) {

        return jdbcTemplate.update(deleteQuery, id) > 0;
    }
}