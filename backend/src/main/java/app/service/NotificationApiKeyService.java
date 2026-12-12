package app.service;

import java.util.List;

import app.dto.NotificationApiKeyRequest;
import app.dto.NotificationApiKeyResponse;
import app.dto.NotificationApiKeyFilterRequest;
import app.dto.NotificationApiKeyPageResponse;

public interface NotificationApiKeyService {

    // Create a new API key
    NotificationApiKeyResponse createApiKey(
            NotificationApiKeyRequest request);

    // Fetch all API keys (retain for existing endpoint compatibility)
    List<NotificationApiKeyResponse> getAllApiKeys();

    // Search, filter, sort and paginate API keys
    NotificationApiKeyPageResponse getFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest);

    // Fetch API key by ID
    NotificationApiKeyResponse getApiKeyById(Long apiKeyId);

    // Revoke API key
    NotificationApiKeyResponse revokeApiKey(Long apiKeyId);

    // Delete revoked API key
    void deleteApiKey(Long apiKeyId);
}