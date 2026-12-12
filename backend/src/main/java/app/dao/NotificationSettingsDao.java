package app.dao;

import app.entity.NotificationSettings;

public interface NotificationSettingsDao {

    // Fetch existing notification settings
    NotificationSettings getNotificationSettings();

    // Insert initial notification settings
    int insertNotificationSettings(NotificationSettings notificationSettings);

    // Update existing notification settings
    int updateNotificationSettings(NotificationSettings notificationSettings);
}