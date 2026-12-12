package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.PaymentGatewayConfig;

@Component
public class PaymentGatewayConfigRowMapper
        implements RowMapper<PaymentGatewayConfig> {

    @Override
    public PaymentGatewayConfig mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PaymentGatewayConfig config = new PaymentGatewayConfig();

        config.setConfigId(rs.getLong("config_id"));
        config.setRazorpayKeyId(rs.getString("razorpay_key_id"));
        config.setRazorpayKeySecret(rs.getString("razorpay_key_secret"));
        config.setWebhookSecret(rs.getString("webhook_secret"));
        config.setWebhookUrl(rs.getString("webhook_url"));
        config.setEnvironment(rs.getString("environment"));
        config.setGatewayEnabled(rs.getBoolean("gateway_enabled"));
        config.setConnectionStatus(rs.getString("connection_status"));

        if (rs.getTimestamp("created_at") != null) {
            config.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            config.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return config;
    }
}