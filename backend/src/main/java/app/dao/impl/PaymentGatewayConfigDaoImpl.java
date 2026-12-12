package app.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PaymentGatewayConfigDao;
import app.entity.PaymentGatewayConfig;
import app.mapper.PaymentGatewayConfigRowMapper;

@Repository
public class PaymentGatewayConfigDaoImpl implements PaymentGatewayConfigDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentGatewayConfigRowMapper paymentGatewayConfigRowMapper;

    @Value("${paymentGateway.getConfiguration}")
    private String getConfigurationQuery;

    @Value("${paymentGateway.insertConfiguration}")
    private String insertConfigurationQuery;

    @Value("${paymentGateway.updateConfiguration}")
    private String updateConfigurationQuery;

    @Value("${paymentGateway.updateConnectionStatus}")
    private String updateConnectionStatusQuery;

    @Value("${paymentGateway.updateGatewayStatus}")
    private String updateGatewayStatusQuery;

    // Fetch existing Razorpay gateway configuration
    @Override
    public PaymentGatewayConfig getGatewayConfiguration() {

        try {

            return jdbcTemplate.queryForObject(
                    getConfigurationQuery,
                    paymentGatewayConfigRowMapper
            );

        } catch (EmptyResultDataAccessException e) {

            return null;
        }
    }

    // Insert new Razorpay gateway configuration
    @Override
    public int insertGatewayConfiguration(
            PaymentGatewayConfig gatewayConfig) {

        return jdbcTemplate.update(
                insertConfigurationQuery,
                gatewayConfig.getRazorpayKeyId(),
                gatewayConfig.getRazorpayKeySecret(),
                gatewayConfig.getWebhookSecret(),
                gatewayConfig.getWebhookUrl(),
                gatewayConfig.getEnvironment(),
                gatewayConfig.getGatewayEnabled()
        );
    }

    // Update existing Razorpay gateway configuration
    @Override
    public int updateGatewayConfiguration(
            PaymentGatewayConfig gatewayConfig) {

        return jdbcTemplate.update(
                updateConfigurationQuery,
                gatewayConfig.getRazorpayKeyId(),
                gatewayConfig.getRazorpayKeySecret(),
                gatewayConfig.getWebhookSecret(),
                gatewayConfig.getWebhookUrl(),
                gatewayConfig.getEnvironment(),
                gatewayConfig.getGatewayEnabled(),
                gatewayConfig.getConnectionStatus(),
                gatewayConfig.getConfigId()
        );
    }

    // Update gateway connection status
    @Override
    public int updateConnectionStatus(
            Long configId,
            String connectionStatus) {

        return jdbcTemplate.update(
                updateConnectionStatusQuery,
                connectionStatus,
                connectionStatus,
                configId
        );
    }

    // Enable or disable payment gateway
    @Override
    public int updateGatewayStatus(
            Long configId,
            Boolean gatewayEnabled) {

        return jdbcTemplate.update(
                updateGatewayStatusQuery,
                gatewayEnabled,
                configId
        );
    }
}