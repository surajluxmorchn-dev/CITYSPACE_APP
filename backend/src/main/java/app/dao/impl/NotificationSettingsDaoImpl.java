package app.dao.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.NotificationSettingsDao;
import app.entity.NotificationSettings;

@Repository
public class NotificationSettingsDaoImpl implements NotificationSettingsDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${notificationSettings.getSettings}")
    private String getSettingsQuery;

    @Value("${notificationSettings.insertSettings}")
    private String insertSettingsQuery;

    @Value("${notificationSettings.updateSettings}")
    private String updateSettingsQuery;

    @Override
    public NotificationSettings getNotificationSettings() {

        try {
            return jdbcTemplate.queryForObject(
                getSettingsQuery,
                (rs, rowNum) -> {
                    NotificationSettings settings = new NotificationSettings();

                    settings.setSettingsId(rs.getLong("settings_id"));
                    settings.setEmailEnabled(rs.getBoolean("email_enabled"));
                    settings.setSmsEnabled(rs.getBoolean("sms_enabled"));
                    settings.setPushEnabled(rs.getBoolean("push_enabled"));

                    if (rs.getTimestamp("updated_at") != null) {
                        settings.setUpdatedAt(
                            rs.getTimestamp("updated_at").toLocalDateTime()
                        );
                    }

                    settings.setUpdatedBy(rs.getString("updated_by"));

                    return settings;
                }
            );

        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int insertNotificationSettings(NotificationSettings notificationSettings) {

        return jdbcTemplate.update(
            insertSettingsQuery,
            notificationSettings.getEmailEnabled(),
            notificationSettings.getSmsEnabled(),
            notificationSettings.getPushEnabled(),
            notificationSettings.getUpdatedBy()
        );
    }

    @Override
    public int updateNotificationSettings(NotificationSettings notificationSettings) {

        return jdbcTemplate.update(
            updateSettingsQuery,
            notificationSettings.getEmailEnabled(),
            notificationSettings.getSmsEnabled(),
            notificationSettings.getPushEnabled(),
            notificationSettings.getUpdatedBy(),
            notificationSettings.getSettingsId()
        );
    }
}