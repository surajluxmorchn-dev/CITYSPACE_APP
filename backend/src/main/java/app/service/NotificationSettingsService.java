package app.service;

import app.dto.NotificationSettingsRequest;
import app.dto.NotificationSettingsResponse;

public interface NotificationSettingsService {

    // Fetch current notification settings
    NotificationSettingsResponse getNotificationSettings();

    // Update notification settings
    NotificationSettingsResponse updateNotificationSettings(
            NotificationSettingsRequest request
    );
}