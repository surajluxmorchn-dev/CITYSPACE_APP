package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.NotificationGatewayConfigDao;
import app.entity.NotificationGatewayConfig;

@Repository
public class NotificationGatewayConfigDaoImpl implements NotificationGatewayConfigDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${notificationGateway.getAll}")
    private String getAllQuery;

    @Value("${notificationGateway.getByChannel}")
    private String getByChannelQuery;

    @Value("${notificationGateway.insert}")
    private String insertQuery;

    @Value("${notificationGateway.update}")
    private String updateQuery;

    // Fetch all gateway configurations
    @Override
    public List<NotificationGatewayConfig> getAllGatewayConfigurations() {

        return jdbcTemplate.query(
                getAllQuery,
                (rs, rowNum) -> {

                    NotificationGatewayConfig config =
                            new NotificationGatewayConfig();

                    config.setConfigId(rs.getLong("config_id"));
                    config.setChannel(rs.getString("channel"));
                    config.setProvider(rs.getString("provider"));
                    config.setSenderEmail(rs.getString("sender_email"));
                    config.setSenderId(rs.getString("sender_id"));
                    config.setConnectionStatus(
                            rs.getString("connection_status"));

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
        );
    }

    // Fetch gateway configuration by channel
    @Override
    public NotificationGatewayConfig getGatewayConfigurationByChannel(
            String channel) {

        try {

            return jdbcTemplate.queryForObject(
                    getByChannelQuery,
                    (rs, rowNum) -> {

                        NotificationGatewayConfig config =
                                new NotificationGatewayConfig();

                        config.setConfigId(rs.getLong("config_id"));
                        config.setChannel(rs.getString("channel"));
                        config.setProvider(rs.getString("provider"));
                        config.setSenderEmail(rs.getString("sender_email"));
                        config.setSenderId(rs.getString("sender_id"));
                        config.setConnectionStatus(
                                rs.getString("connection_status"));

                        if (rs.getTimestamp("created_at") != null) {
                            config.setCreatedAt(
                                    rs.getTimestamp("created_at").toLocalDateTime());
                        }

                        if (rs.getTimestamp("updated_at") != null) {
                            config.setUpdatedAt(
                                    rs.getTimestamp("updated_at").toLocalDateTime());
                        }

                        return config;
                    },
                    channel
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Insert new gateway configuration
    @Override
    public int insertGatewayConfiguration(
            NotificationGatewayConfig gatewayConfig) {

        return jdbcTemplate.update(
                insertQuery,
                gatewayConfig.getChannel(),
                gatewayConfig.getProvider(),
                gatewayConfig.getSenderEmail(),
                gatewayConfig.getSenderId(),
                gatewayConfig.getConnectionStatus()
        );
    }

    // Update existing gateway configuration
    @Override
    public int updateGatewayConfiguration(
            NotificationGatewayConfig gatewayConfig) {

        return jdbcTemplate.update(
                updateQuery,
                gatewayConfig.getProvider(),
                gatewayConfig.getSenderEmail(),
                gatewayConfig.getSenderId(),
                gatewayConfig.getConnectionStatus(),
                gatewayConfig.getConfigId()
        );
    }
}