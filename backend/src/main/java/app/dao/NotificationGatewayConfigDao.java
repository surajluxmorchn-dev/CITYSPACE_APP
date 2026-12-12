package app.dao;

import java.util.List;

import app.entity.NotificationGatewayConfig;

public interface NotificationGatewayConfigDao {

    // Fetch all gateway configurations
    List<NotificationGatewayConfig> getAllGatewayConfigurations();

    // Fetch gateway configuration by channel
    NotificationGatewayConfig getGatewayConfigurationByChannel(String channel);

    // Insert new gateway configuration
    int insertGatewayConfiguration(
            NotificationGatewayConfig gatewayConfig
    );

    // Update existing gateway configuration
    int updateGatewayConfiguration(
            NotificationGatewayConfig gatewayConfig
    );
}