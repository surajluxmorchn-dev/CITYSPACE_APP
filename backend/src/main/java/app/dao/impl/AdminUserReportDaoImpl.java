
package app.dao.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminUserReportDao;
import app.dto.AdminUserActivityDto;
import app.dto.AdminUserReportDto;
import app.mapper.AdminUserActivityRowMapper;
import app.mapper.AdminUserReportRowMapper;

@Repository
@PropertySource("classpath:sql.properties")
public class AdminUserReportDaoImpl implements AdminUserReportDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${admin.userReport.getUserEngagement}")
    private String getUserEngagementQuery;

    @Value("${admin.userReport.getUserActivities}")
    private String getUserActivitiesQuery;

    public AdminUserReportDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AdminUserReportDto getUserReport(
            String period,
            LocalDateTime startDate,
            LocalDateTime endDate,
            LocalDateTime comparisonStartDate) {

        return jdbcTemplate.queryForObject(
                getUserEngagementQuery,
                new AdminUserReportRowMapper(),

                // Period
                period,

                // Active users
                startDate,
                endDate,

                // New users
                startDate,
                endDate,

                // Returning users
                startDate,
                endDate,
                startDate,

                // Current activity for retention
                startDate,
                endDate,

                // Previous activity for retention
                comparisonStartDate,
                startDate
        );
    }

    @Override
    public List<AdminUserActivityDto> getUserActivities() {

        return jdbcTemplate.query(
                getUserActivitiesQuery,
                new AdminUserActivityRowMapper()
        );
    }
}
