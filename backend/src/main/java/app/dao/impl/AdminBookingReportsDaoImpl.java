package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminBookingReportsDao;
import app.dto.AdminBookingReportsDto;
import app.mapper.AdminBookingReportsRowMapper;

@Repository
@PropertySource("classpath:sql.properties")
public class AdminBookingReportsDaoImpl
        implements AdminBookingReportsDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${admin.bookingReports.getAll}")
    private String getAllBookingReportsQuery;

    public AdminBookingReportsDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<AdminBookingReportsDto> getAllBookingReports() {

        return jdbcTemplate.query(
                getAllBookingReportsQuery,
                new AdminBookingReportsRowMapper()
        );
    }
}