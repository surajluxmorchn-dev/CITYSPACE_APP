package app.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.NotificationSettingsDao;
import app.dto.NotificationSettingsRequest;
import app.dto.NotificationSettingsResponse;
import app.entity.NotificationSettings;
import app.service.NotificationSettingsService;

@Service
@Transactional
public class NotificationSettingsServiceImpl implements NotificationSettingsService {

    @Autowired
    private NotificationSettingsDao notificationSettingsDao;

    // Fetch current notification settings
    @Override
    public NotificationSettingsResponse getNotificationSettings() {

        NotificationSettings settings =
                notificationSettingsDao.getNotificationSettings();

        // Create default settings if no record exists
        if (settings == null) {

            settings = new NotificationSettings();
            settings.setUpdatedBy("ADMIN");

            notificationSettingsDao.insertNotificationSettings(settings);

            settings = notificationSettingsDao.getNotificationSettings();
        }

        return mapToResponse(settings);
    }

    // Update notification settings
    @Override
    public NotificationSettingsResponse updateNotificationSettings(
            NotificationSettingsRequest request) {

        // Fetch existing settings
        NotificationSettings settings =
                notificationSettingsDao.getNotificationSettings();

        // Create default settings if no record exists
        if (settings == null) {
            settings = new NotificationSettings();
        }

        // Update only the fields provided in the request
        if (request.getEmailEnabled() != null) {
            settings.setEmailEnabled(request.getEmailEnabled());
        }

        if (request.getSmsEnabled() != null) {
            settings.setSmsEnabled(request.getSmsEnabled());
        }

        if (request.getPushEnabled() != null) {
            settings.setPushEnabled(request.getPushEnabled());
        }

        settings.setUpdatedBy("ADMIN");

        // Insert or update based on record availability
        if (settings.getSettingsId() == null) {

            notificationSettingsDao.insertNotificationSettings(settings);

        } else {

            notificationSettingsDao.updateNotificationSettings(settings);
        }

        // Fetch updated settings
        NotificationSettings updatedSettings =
                notificationSettingsDao.getNotificationSettings();

        return mapToResponse(updatedSettings);
    }

    // Convert Entity to Response DTO
    private NotificationSettingsResponse mapToResponse(
            NotificationSettings settings) {

        NotificationSettingsResponse response =
                new NotificationSettingsResponse();

        response.setSettingsId(settings.getSettingsId());
        response.setEmailEnabled(settings.getEmailEnabled());
        response.setSmsEnabled(settings.getSmsEnabled());
        response.setPushEnabled(settings.getPushEnabled());
        response.setUpdatedAt(settings.getUpdatedAt());
        response.setUpdatedBy(settings.getUpdatedBy());

        return response;
    }
}