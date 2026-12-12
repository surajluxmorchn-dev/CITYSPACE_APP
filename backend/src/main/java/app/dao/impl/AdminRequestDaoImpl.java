package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminRequestDao;
import app.dto.RequestDto;
import app.mapper.AdminRequestRowMapper;

@Repository
public class AdminRequestDaoImpl implements AdminRequestDao {

    private final JdbcTemplate jdbcTemplate;

    private final AdminRequestRowMapper rowMapper;

    @Value("${admin.request_list}")
    private String getAdminRequestsSql;

    public AdminRequestDaoImpl(
            JdbcTemplate jdbcTemplate,
            AdminRequestRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<RequestDto> getAdminRequests() {

        return jdbcTemplate.query(
                getAdminRequestsSql,
                rowMapper
        );
    }
}