package app.dao;

import java.util.List;

import app.dto.NotificationApiKeyFilterRequest;
import app.entity.NotificationApiKey;

public interface NotificationApiKeyDao {

    // Create API Key
    int insertApiKey(NotificationApiKey apiKey);

    // Get API Key by ID
    NotificationApiKey getApiKeyById(Long apiKeyId);

    // Get API Key by Hash
    NotificationApiKey getApiKeyByHash(String keyHash);

    // Get all API Keys (existing method)
    List<NotificationApiKey> getAllApiKeys();

    // Search, Filter, Sort and Paginate API Keys
    List<NotificationApiKey> getFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest,
            int offset,
            int limit);

    // Get total count for filtered API Keys
    long countFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest);

    // Update API Key Status
    int updateApiKeyStatus(NotificationApiKey apiKey);

    // Update Last Used Date
    int updateLastUsedAt(Long apiKeyId);

    // Delete API Key
    int deleteApiKey(Long apiKeyId);
}