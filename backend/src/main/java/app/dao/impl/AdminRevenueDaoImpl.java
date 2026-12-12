package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminRevenueDao;
import app.dto.AdminRevenueDto;
import app.mapper.AdminRevenueRowMapper;

@Repository
@PropertySource("classpath:sql.properties")
public class AdminRevenueDaoImpl implements AdminRevenueDao {

    private final JdbcTemplate jdbcTemplate;

    private final AdminRevenueRowMapper rowMapper;

    @Value("${adminrevenue.getSummary}")
    private String getRevenueSummaryQuery;

    public AdminRevenueDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminRevenueRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<AdminRevenueDto> getRevenueSummary() {

        return jdbcTemplate.query(
                getRevenueSummaryQuery,
                rowMapper
        );
    }
}