package app.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.NotificationApiKeyDao;
import app.dto.NotificationApiKeyRequest;
import app.dto.NotificationApiKeyResponse;
import app.dto.NotificationApiKeyFilterRequest;
import app.dto.NotificationApiKeyPageResponse;
import app.entity.NotificationApiKey;
import app.service.NotificationApiKeyService;

@Service
@Transactional
public class NotificationApiKeyServiceImpl
        implements NotificationApiKeyService {

    @Autowired
    private NotificationApiKeyDao notificationApiKeyDao;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final List<String> SUPPORTED_CHANNELS =
            Arrays.asList("EMAIL", "SMS", "PUSH");

    private static final List<String> SUPPORTED_STATUSES =
            Arrays.asList("ACTIVE", "REVOKED", "EXPIRED");

    private static final List<String> SUPPORTED_SORT_FIELDS =
            Arrays.asList(
                    "createdAt",
                    "keyName",
                    "channel",
                    "status",
                    "expiresAt",
                    "lastUsedAt"
            );

    // Create a new API key
    @Override
    public NotificationApiKeyResponse createApiKey(
            NotificationApiKeyRequest request) {

        validateRequest(request);

        String channel = request.getChannel().trim().toUpperCase();

        String apiKey = generateApiKey();

        String keyHash = generateHash(apiKey);

        NotificationApiKey notificationApiKey =
                new NotificationApiKey();

        notificationApiKey.setKeyName(request.getKeyName().trim());
        notificationApiKey.setKeyHash(keyHash);
        notificationApiKey.setKeyPrefix(apiKey.substring(0, 16));
        notificationApiKey.setChannel(channel);
        notificationApiKey.setExpiresAt(request.getExpiresAt());
        notificationApiKey.setStatus("ACTIVE");
        notificationApiKey.setCreatedAt(LocalDateTime.now());

        notificationApiKeyDao.insertApiKey(notificationApiKey);

        NotificationApiKey savedApiKey =
                notificationApiKeyDao.getApiKeyByHash(keyHash);

        if (savedApiKey == null) {
            throw new RuntimeException(
                    "Unable to retrieve generated API key");
        }

        return mapToResponse(savedApiKey, apiKey);
    }

    // Fetch all API keys
    @Override
    public List<NotificationApiKeyResponse> getAllApiKeys() {

        List<NotificationApiKey> apiKeys =
                notificationApiKeyDao.getAllApiKeys();

        return apiKeys.stream()
                .map(apiKey -> mapToResponse(apiKey, null))
                .collect(Collectors.toList());
    }

    // Search, filter, sort and paginate API keys
    @Override
    public NotificationApiKeyPageResponse getFilteredApiKeys(
            NotificationApiKeyFilterRequest filterRequest) {

        validateFilterRequest(filterRequest);

        int page = filterRequest.getPage();
        int size = filterRequest.getSize();

        int offset = page * size;

        List<NotificationApiKey> apiKeys =
                notificationApiKeyDao.getFilteredApiKeys(
                        filterRequest,
                        offset,
                        size
                );

        long totalRecords =
                notificationApiKeyDao.countFilteredApiKeys(
                        filterRequest
                );

        int totalPages = (int) Math.ceil(
                (double) totalRecords / size
        );

        List<NotificationApiKeyResponse> content =
                apiKeys.stream()
                        .map(apiKey -> mapToResponse(apiKey, null))
                        .collect(Collectors.toList());

        NotificationApiKeyPageResponse response =
                new NotificationApiKeyPageResponse();

        response.setContent(content);
        response.setPage(page);
        response.setSize(size);
        response.setTotalRecords(totalRecords);
        response.setTotalPages(totalPages);
        response.setHasNext(page + 1 < totalPages);
        response.setHasPrevious(page > 0);

        return response;
    }

    // Validate filter and pagination request
    private void validateFilterRequest(
            NotificationApiKeyFilterRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Filter request cannot be empty");
        }

        if (request.getPage() == null || request.getPage() < 0) {
            throw new IllegalArgumentException(
                    "Page number must be zero or greater");
        }

        if (request.getSize() == null
                || request.getSize() <= 0
                || request.getSize() > 100) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (request.getChannel() != null
                && !request.getChannel().trim().isEmpty()) {

            String channel = request.getChannel().trim().toUpperCase();

            if (!SUPPORTED_CHANNELS.contains(channel)) {
                throw new IllegalArgumentException(
                        "Invalid channel. Supported channels: EMAIL, SMS, PUSH");
            }

            request.setChannel(channel);
        }

        if (request.getStatus() != null
                && !request.getStatus().trim().isEmpty()) {

            String status = request.getStatus().trim().toUpperCase();

            if (!SUPPORTED_STATUSES.contains(status)) {
                throw new IllegalArgumentException(
                        "Invalid status. Supported statuses: ACTIVE, REVOKED, EXPIRED");
            }

            request.setStatus(status);
        }

        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        if (request.getSortBy() == null
                || request.getSortBy().trim().isEmpty()) {

            request.setSortBy("createdAt");
        }

        if (!SUPPORTED_SORT_FIELDS.contains(request.getSortBy())) {
            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        if (request.getSortDirection() == null
                || request.getSortDirection().trim().isEmpty()) {

            request.setSortDirection("DESC");
        }

        String direction =
                request.getSortDirection().trim().toUpperCase();

        if (!direction.equals("ASC") && !direction.equals("DESC")) {
            throw new IllegalArgumentException(
                    "Sort direction must be ASC or DESC");
        }

        request.setSortDirection(direction);
    }

    // Fetch API key by ID
    @Override
    public NotificationApiKeyResponse getApiKeyById(Long apiKeyId) {

        NotificationApiKey apiKey =
                notificationApiKeyDao.getApiKeyById(apiKeyId);

        if (apiKey == null) {
            throw new RuntimeException("API key not found");
        }

        return mapToResponse(apiKey, null);
    }

    // Revoke API key
    @Override
    public NotificationApiKeyResponse revokeApiKey(Long apiKeyId) {

        NotificationApiKey apiKey =
                notificationApiKeyDao.getApiKeyById(apiKeyId);

        if (apiKey == null) {
            throw new RuntimeException("API key not found");
        }

        if ("REVOKED".equals(apiKey.getStatus())) {
            throw new RuntimeException("API key is already revoked");
        }

        if (isExpired(apiKey)) {
            throw new RuntimeException(
                    "Expired API keys cannot be revoked");
        }

        apiKey.setStatus("REVOKED");
        apiKey.setRevokedAt(LocalDateTime.now());

        notificationApiKeyDao.updateApiKeyStatus(apiKey);

        NotificationApiKey updatedApiKey =
                notificationApiKeyDao.getApiKeyById(apiKeyId);

        return mapToResponse(updatedApiKey, null);
    }

    // Delete revoked API key
    @Override
    public void deleteApiKey(Long apiKeyId) {

        NotificationApiKey apiKey =
                notificationApiKeyDao.getApiKeyById(apiKeyId);

        if (apiKey == null) {
            throw new RuntimeException("API key not found");
        }

        if (!"REVOKED".equals(apiKey.getStatus())) {
            throw new RuntimeException(
                    "Only revoked API keys can be deleted");
        }

        int result = notificationApiKeyDao.deleteApiKey(apiKeyId);

        if (result == 0) {
            throw new RuntimeException(
                    "Unable to delete API key");
        }
    }

    // Generate cryptographically secure API key
    private String generateApiKey() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return "cs_live_" + HexFormat.of().formatHex(randomBytes);
    }

    // Generate SHA-256 hash
    private String generateHash(String apiKey) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    apiKey.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate API key hash", e);
        }
    }

    // Validate API key creation request
    private void validateRequest(NotificationApiKeyRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request cannot be empty");
        }

        if (request.getKeyName() == null
                || request.getKeyName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "API key name is required");
        }

        if (request.getChannel() == null
                || request.getChannel().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Notification channel is required");
        }

        String channel = request.getChannel().trim().toUpperCase();

        if (!SUPPORTED_CHANNELS.contains(channel)) {

            throw new IllegalArgumentException(
                    "Invalid channel. Supported channels: EMAIL, SMS, PUSH");
        }

        if (request.getExpiresAt() != null
                && !request.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Expiry date must be in the future");
        }
    }

    // Check whether API key has expired
    private boolean isExpired(NotificationApiKey apiKey) {

        return apiKey.getExpiresAt() != null
                && !apiKey.getExpiresAt().isAfter(LocalDateTime.now());
    }

    // Convert Entity to Response DTO
    private NotificationApiKeyResponse mapToResponse(
            NotificationApiKey apiKey,
            String fullApiKey) {

        NotificationApiKeyResponse response =
                new NotificationApiKeyResponse();

        response.setApiKeyId(apiKey.getApiKeyId());
        response.setKeyName(apiKey.getKeyName());

        // Full API key returned only during creation
        response.setApiKey(fullApiKey);

        // Masked API key for subsequent requests
        response.setMaskedKey(
                apiKey.getKeyPrefix() + "••••••••");

        response.setChannel(apiKey.getChannel());
        response.setExpiresAt(apiKey.getExpiresAt());
        response.setLastUsedAt(apiKey.getLastUsedAt());

        if (isExpired(apiKey)
                && "ACTIVE".equals(apiKey.getStatus())) {

            response.setStatus("EXPIRED");

        } else {

            response.setStatus(apiKey.getStatus());
        }

        response.setCreatedAt(apiKey.getCreatedAt());
        response.setRevokedAt(apiKey.getRevokedAt());

        return response;
    }
}