package app.dao.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import app.dao.PutRequestDao;

@Component
public class PutRequestDaoImpl implements PutRequestDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${put.request.updateStatus}")
    private String updateStatusQuery;

    public PutRequestDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int updateRequestStatus(
            String requestId,
            String status,
            LocalDateTime updatedAt,
            String updatedBy) {

        return jdbcTemplate.update(
                updateStatusQuery,
                status,
                updatedAt,
                updatedBy,
                requestId
        );
    }
}