
package app.dao.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import app.dao.AdminPasswordResetTokendao;
import app.entity.AdminPasswordResetToken;
import app.mapper.AdminPasswordResetTokenRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class AdminPasswordResetTokendaoImpl
        implements AdminPasswordResetTokendao {

    private final JdbcTemplate jdbcTemplate;
    private final AdminPasswordResetTokenRowMapper rowMapper;

    @Value("${reset.token.insert}")
    private String insertQuery;

    @Value("${reset.token.findLatest}")
    private String findLatestQuery;

    @Value("${reset.token.markUsed}")
    private String markUsedQuery;

    @Value("${reset.token.invalidate}")
    private String invalidateQuery;

    @Override
    public boolean saveToken(AdminPasswordResetToken token) {

        int result = jdbcTemplate.update(
                insertQuery,
                token.getAdminId(),
                token.getTokenHash(),
                token.getExpiryTime()
        );

        return result > 0;
    }

    @Override
    public Optional<AdminPasswordResetToken> findLatestToken(
            Long adminId) {

        return jdbcTemplate.query(
                findLatestQuery,
                rowMapper,
                adminId
        ).stream().findFirst();
    }

    @Override
    public boolean markTokenAsUsed(Long tokenId) {

        int result = jdbcTemplate.update(
                markUsedQuery,
                tokenId
        );

        return result > 0;
    }

    @Override
    public boolean invalidatePreviousTokens(Long adminId) {

        jdbcTemplate.update(invalidateQuery, adminId);

        return true;
    }
}
