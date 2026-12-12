package app.dao.impl;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.NotificationApiKeyDao;
import app.dto.NotificationApiKeyFilterRequest;
import app.entity.NotificationApiKey;

@Repository
public class NotificationApiKeyDaoImpl implements NotificationApiKeyDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${notificationApiKey.insert}")
    private String insertQuery;

    @Value("${notificationApiKey.getById}")
    private String getByIdQuery;

    @Value("${notificationApiKey.getByHash}")
    private String getByHashQuery;

    @Value("${notificationApiKey.getAll}")
    private String getAllQuery;

    @Value("${notificationApiKey.getFiltered}")
    private String getFilteredQuery;

    @Value("${notificationApiKey.countFiltered}")
    private String countFilteredQuery;

    @Value("${notificationApiKey.updateStatus}")
    private String updateStatusQuery;

    @Value("${notificationApiKey.updateLastUsed}")
    private String updateLastUsedQuery;

    @Value("${notificationApiKey.delete}")
    private String deleteQuery;

    // Insert a new API key
    @Override
    public int insertApiKey(NotificationApiKey apiKey) {

        return jdbcTemplate.update(
                insertQuery,
                apiKey.getKeyName(),
                apiKey.getKeyHash(),
                apiKey.getKeyPrefix(),
                apiKey.getChannel(),
                apiKey.getExpiresAt(),
                apiKey.getStatus()
        );
    }

    // Fetch API key by ID
    @Override
    public NotificationApiKey getApiKeyById(Long apiKeyId) {

        try {

            return jdbcTemplate.queryForObject(
                    getByIdQuery,
                    (rs, rowNum) -> mapApiKey(rs),
                    apiKeyId
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Fetch API key by hash
    @Override
    public NotificationApiKey getApiKeyByHash(String keyHash) {

        try {

            return jdbcTemplate.queryForObject(
                    getByHashQuery,
                    (rs, rowNum) -> mapApiKey(rs),
                    keyHash
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Fetch all API keys
    @Override
    public List<NotificationApiKey> getAllApiKeys() {

        return jdbcTemplate.query(
                getAllQuery,
                (rs, rowNum) -> mapApiKey(rs)
        );
    }

    // Search, filter, sort and paginate API keys
    @Override
    public List<NotificationApiKey> getFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest,
            int offset,
            int limit) {

        String search = normalize(filterRequest.getSearch());
        String channel = normalize(filterRequest.getChannel());
        String status = normalize(filterRequest.getStatus());

        Timestamp startDate = filterRequest.getStartDate() != null
                ? Timestamp.valueOf(filterRequest.getStartDate().atStartOfDay())
                : null;

        Timestamp endDate = filterRequest.getEndDate() != null
                ? Timestamp.valueOf(filterRequest.getEndDate().atStartOfDay())
                : null;

        // Validate sorting column using an allowlist
        String sortColumn = getSortColumn(filterRequest.getSortBy());

        String sortDirection = "ASC".equalsIgnoreCase(
                filterRequest.getSortDirection()) ? "ASC" : "DESC";

        // Replace the default sorting clause from sql.properties
        String finalQuery = getFilteredQuery.replace(
                "ORDER BY created_at DESC",
                "ORDER BY " + sortColumn + " " + sortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                (rs, rowNum) -> mapApiKey(rs),

                search, search,
                channel, channel,
                status, status,
                startDate, startDate,
                endDate, endDate,
                limit,
                offset
        );
    }

    // Count filtered API keys
    @Override
    public long countFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest) {

        String search = normalize(filterRequest.getSearch());
        String channel = normalize(filterRequest.getChannel());
        String status = normalize(filterRequest.getStatus());

        Timestamp startDate = filterRequest.getStartDate() != null
                ? Timestamp.valueOf(filterRequest.getStartDate().atStartOfDay())
                : null;

        Timestamp endDate = filterRequest.getEndDate() != null
                ? Timestamp.valueOf(filterRequest.getEndDate().atStartOfDay())
                : null;

        Long count = jdbcTemplate.queryForObject(
                countFilteredQuery,
                Long.class,

                search, search,
                channel, channel,
                status, status,
                startDate, startDate,
                endDate, endDate
        );

        return count != null ? count : 0L;
    }

    // Normalize empty strings to null
    private String normalize(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    // Allow only supported sorting columns
    private String getSortColumn(String sortBy) {

        if (sortBy == null) {
            return "created_at";
        }

        switch (sortBy) {

            case "keyName":
                return "key_name";

            case "channel":
                return "channel";

            case "status":
                return "status";

            case "expiresAt":
                return "expires_at";

            case "lastUsedAt":
                return "last_used_at";

            case "createdAt":
            default:
                return "created_at";
        }
    }

    // Update API key status
    @Override
    public int updateApiKeyStatus(NotificationApiKey apiKey) {

        return jdbcTemplate.update(
                updateStatusQuery,
                apiKey.getStatus(),
                apiKey.getApiKeyId()
        );
    }

    // Update last used timestamp
    @Override
    public int updateLastUsedAt(Long apiKeyId) {

        return jdbcTemplate.update(
                updateLastUsedQuery,
                apiKeyId
        );
    }

    // Delete revoked API key
    @Override
    public int deleteApiKey(Long apiKeyId) {

        return jdbcTemplate.update(
                deleteQuery,
                apiKeyId
        );
    }

    // Map ResultSet to Entity
    private NotificationApiKey mapApiKey(
            java.sql.ResultSet rs) throws java.sql.SQLException {

        NotificationApiKey apiKey = new NotificationApiKey();

        apiKey.setApiKeyId(rs.getLong("api_key_id"));
        apiKey.setKeyName(rs.getString("key_name"));
        apiKey.setKeyHash(rs.getString("key_hash"));
        apiKey.setKeyPrefix(rs.getString("key_prefix"));
        apiKey.setChannel(rs.getString("channel"));
        apiKey.setStatus(rs.getString("status"));

        Timestamp expiresAt = rs.getTimestamp("expires_at");
        if (expiresAt != null) {
            apiKey.setExpiresAt(expiresAt.toLocalDateTime());
        }

        Timestamp lastUsedAt = rs.getTimestamp("last_used_at");
        if (lastUsedAt != null) {
            apiKey.setLastUsedAt(lastUsedAt.toLocalDateTime());
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            apiKey.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp revokedAt = rs.getTimestamp("revoked_at");
        if (revokedAt != null) {
            apiKey.setRevokedAt(revokedAt.toLocalDateTime());
        }

        return apiKey;
    }
}