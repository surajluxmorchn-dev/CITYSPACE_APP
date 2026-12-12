
package app.dao.impl;

import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ReturningRateDao;

@Repository
public class ReturningRateDaoImpl implements ReturningRateDao {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;

    public ReturningRateDaoImpl(
            JdbcTemplate jdbcTemplate,
            Environment environment) {

        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
    }

    // Save successful user login history
    @Override
    public void saveLoginHistory(String userId) {

        String sql = environment.getRequiredProperty(
                "user.login.history.insert");

        jdbcTemplate.update(sql, userId);
    }

    // Calculate returning user percentage
    @Override
    public double getReturningRate() {

        String sql = environment.getRequiredProperty(
                "total.users.returning.rate");

        Double rate = jdbcTemplate.queryForObject(
                sql,
                Double.class);

        return rate != null ? rate : 0.0;
    }
}
