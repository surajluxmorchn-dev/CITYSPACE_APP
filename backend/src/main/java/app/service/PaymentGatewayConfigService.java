package app.service;

import app.dto.PaymentGatewayConfigRequest;
import app.dto.PaymentGatewayConfigResponse;

public interface PaymentGatewayConfigService {

    // Get Razorpay gateway configuration
    PaymentGatewayConfigResponse getGatewayConfiguration();

    // Create Razorpay gateway configuration
    PaymentGatewayConfigResponse createGatewayConfiguration(
            PaymentGatewayConfigRequest request);

    // Update Razorpay gateway configuration
    PaymentGatewayConfigResponse updateGatewayConfiguration(
            PaymentGatewayConfigRequest request);

    // Enable or disable Razorpay gateway
    PaymentGatewayConfigResponse updateGatewayStatus(
            Boolean gatewayEnabled);

    // Test Razorpay gateway connection
    PaymentGatewayConfigResponse testGatewayConnection();

}