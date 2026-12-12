
package app.dao.impl;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.TotalUsersDao;
import app.dto.DailyUsersResponse;
import app.entity.User;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TotalUsersDaoImpl implements TotalUsersDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;

    // Get total number of registered users
    @Override
    public long countTotalUsers() {

        String sql = environment.getRequiredProperty(
                "total.users.count");

        return jdbcTemplate.queryForObject(
                sql, Long.class);
    }

    // Get all registered users
    @Override
    public List<User> findAllUsers() {

        String sql = environment.getRequiredProperty(
                "total.users.all");

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            User user = new User();

            user.setUserId(rs.getString("user_id"));
            user.setUserName(rs.getString("user_name"));
            user.setEmail(rs.getString("email"));
            user.setUserLocation(rs.getString("user_location"));

            user.setPhoneno(
                    rs.getObject("phoneno", Long.class));

            user.setStatus(rs.getString("status"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            user.setCreatedAt(
                    createdAt != null
                    ? createdAt.toLocalDateTime()
                    : null);

            user.setCreatedBy(rs.getString("created_by"));

            Timestamp updatedAt = rs.getTimestamp("updated_at");
            user.setUpdatedAt(
                    updatedAt != null
                    ? updatedAt.toLocalDateTime()
                    : null);

            user.setUpdatedBy(rs.getString("updated_by"));
            user.setRole(rs.getString("role"));

            return user;
        });
    }

    // Get new users based on selected days
    @Override
    public long countNewUsers(int days) {

        String sql = environment.getRequiredProperty(
                "total.users.new");

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                days - 1);
    }

    // Get active users
    @Override
    public long countActiveUsers() {

        String sql = environment.getRequiredProperty(
                "total.users.active");

        return jdbcTemplate.queryForObject(
                sql, Long.class);
    }

    // Get daily new user registration details
    @Override
    public List<DailyUsersResponse> findDailyNewUsers(int days) {

        String sql = environment.getRequiredProperty(
                "total.users.daily");

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    java.sql.Date registrationDate =
                            rs.getDate("registration_date");

                    long userCount = rs.getLong("user_count");

                    return new DailyUsersResponse(
                            registrationDate != null
                                    ? registrationDate.toLocalDate()
                                    : null,
                            userCount
                    );
                },
                days - 1
        );
    }
    
 // Get users who logged in more than once
    @Override
    public long countReturningUsers() {

        String sql = environment.getRequiredProperty(
                "total.users.returning");

        return jdbcTemplate.queryForObject(
                sql,
                Long.class
        );
    }
}
