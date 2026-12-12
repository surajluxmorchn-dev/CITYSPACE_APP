package app.service.impl;

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.NotificationGatewayConfigDao;
import app.dto.NotificationGatewayConfigRequest;
import app.dto.NotificationGatewayConfigResponse;
import app.entity.NotificationGatewayConfig;
import app.service.NotificationGatewayConfigService;

@Service
@Transactional
public class NotificationGatewayConfigServiceImpl
        implements NotificationGatewayConfigService {

    @Autowired
    private NotificationGatewayConfigDao notificationGatewayConfigDao;

    // Supported notification channels
    private static final List<String> SUPPORTED_CHANNELS =
            Arrays.asList("EMAIL", "SMS", "PUSH");

    // Fetch all gateway configurations
    @Override
    public List<NotificationGatewayConfigResponse> getAllGatewayConfigurations() {

        List<NotificationGatewayConfig> configurations =
                notificationGatewayConfigDao.getAllGatewayConfigurations();

        return configurations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fetch gateway configuration by channel
    @Override
    public NotificationGatewayConfigResponse getGatewayConfigurationByChannel(
            String channel) {

        validateChannel(channel);

        NotificationGatewayConfig config =
                notificationGatewayConfigDao
                        .getGatewayConfigurationByChannel(channel);

        if (config == null) {
            throw new RuntimeException(
                    "Gateway configuration not found for channel: " + channel);
        }

        return mapToResponse(config);
    }

    // Create new gateway configuration
    @Override
    public NotificationGatewayConfigResponse createGatewayConfiguration(
            NotificationGatewayConfigRequest request) {

        String channel = normalizeChannel(request.getChannel());
        String provider = normalizeProvider(request.getProvider());

        validateChannel(channel);
        validateProvider(channel, provider);

        NotificationGatewayConfig existingConfig =
                notificationGatewayConfigDao
                        .getGatewayConfigurationByChannel(channel);

        if (existingConfig != null) {
            throw new RuntimeException(
                    "Gateway configuration already exists for channel: " + channel);
        }

        NotificationGatewayConfig config =
                new NotificationGatewayConfig();

        config.setChannel(channel);
        config.setProvider(provider);
        config.setSenderEmail(request.getSenderEmail());
        config.setSenderId(request.getSenderId());
        config.setConnectionStatus("DISCONNECTED");

        notificationGatewayConfigDao.insertGatewayConfiguration(config);

        NotificationGatewayConfig savedConfig =
                notificationGatewayConfigDao
                        .getGatewayConfigurationByChannel(channel);

        return mapToResponse(savedConfig);
    }

    // Update existing gateway configuration
    @Override
    public NotificationGatewayConfigResponse updateGatewayConfiguration(
            String channel,
            NotificationGatewayConfigRequest request) {

        channel = normalizeChannel(channel);

        validateChannel(channel);

        NotificationGatewayConfig config =
                notificationGatewayConfigDao
                        .getGatewayConfigurationByChannel(channel);

        if (config == null) {
            throw new RuntimeException(
                    "Gateway configuration not found for channel: " + channel);
        }

        // Validate provider only when supplied
        if (request.getProvider() != null
                && !request.getProvider().trim().isEmpty()) {

            String provider = normalizeProvider(request.getProvider());

            validateProvider(channel, provider);

            config.setProvider(provider);
        }

        // Update optional fields only when supplied
        if (request.getSenderEmail() != null) {
            config.setSenderEmail(request.getSenderEmail());
        }

        if (request.getSenderId() != null) {
            config.setSenderId(request.getSenderId());
        }

        // Configuration changes require a fresh connection check
        config.setConnectionStatus("DISCONNECTED");

        notificationGatewayConfigDao.updateGatewayConfiguration(config);

        NotificationGatewayConfig updatedConfig =
                notificationGatewayConfigDao
                        .getGatewayConfigurationByChannel(channel);

        return mapToResponse(updatedConfig);
    }

    // Validate notification channel
    private void validateChannel(String channel) {

        if (channel == null || !SUPPORTED_CHANNELS.contains(channel)) {
            throw new IllegalArgumentException(
                    "Invalid notification channel. Supported channels: EMAIL, SMS, PUSH");
        }
    }

    // Validate provider based on notification channel
    private void validateProvider(String channel, String provider) {

        boolean validProvider = false;

        switch (channel) {

            case "EMAIL":
                validProvider = Arrays.asList("SENDGRID", "SMTP")
                        .contains(provider);
                break;

            case "SMS":
                validProvider = Arrays.asList("TWILIO", "MSG91")
                        .contains(provider);
                break;

            case "PUSH":
                validProvider = Arrays.asList("FCM")
                        .contains(provider);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported notification channel");
        }

        if (!validProvider) {
            throw new IllegalArgumentException(
                    "Invalid provider " + provider
                    + " for notification channel " + channel);
        }
    }

    // Normalize channel
    private String normalizeChannel(String channel) {

        return channel == null ? null : channel.trim().toUpperCase();
    }

    // Normalize provider
    private String normalizeProvider(String provider) {

        return provider == null ? null : provider.trim().toUpperCase();
    }

    // Convert Entity to Response DTO
    private NotificationGatewayConfigResponse mapToResponse(
            NotificationGatewayConfig config) {

        NotificationGatewayConfigResponse response =
                new NotificationGatewayConfigResponse();

        response.setConfigId(config.getConfigId());
        response.setChannel(config.getChannel());
        response.setProvider(config.getProvider());
        response.setSenderEmail(config.getSenderEmail());
        response.setSenderId(config.getSenderId());
        response.setConnectionStatus(config.getConnectionStatus());
        response.setCreatedAt(config.getCreatedAt());
        response.setUpdatedAt(config.getUpdatedAt());

        return response;
    }
}