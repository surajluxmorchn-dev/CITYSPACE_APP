package app.service;

import java.util.List;

import app.dto.NotificationGatewayConfigRequest;
import app.dto.NotificationGatewayConfigResponse;

public interface NotificationGatewayConfigService {

    // Fetch all gateway configurations
    List<NotificationGatewayConfigResponse> getAllGatewayConfigurations();

    // Fetch gateway configuration by channel
    NotificationGatewayConfigResponse getGatewayConfigurationByChannel(
            String channel
    );

    // Create gateway configuration
    NotificationGatewayConfigResponse createGatewayConfiguration(
            NotificationGatewayConfigRequest request
    );

    // Update gateway configuration
    NotificationGatewayConfigResponse updateGatewayConfiguration(
            String channel,
            NotificationGatewayConfigRequest request
    );
}