package app.dao;

import app.entity.PaymentGatewayConfig;

public interface PaymentGatewayConfigDao {

    // Fetch existing gateway configuration
    PaymentGatewayConfig getGatewayConfiguration();

    // Insert new gateway configuration
    int insertGatewayConfiguration(
            PaymentGatewayConfig gatewayConfig);

    // Update existing gateway configuration
    int updateGatewayConfiguration(
            PaymentGatewayConfig gatewayConfig);

    // Update gateway connection status
    int updateConnectionStatus(
            Long configId,
            String connectionStatus);

    // Enable or disable payment gateway
    int updateGatewayStatus(
            Long configId,
            Boolean gatewayEnabled);
}