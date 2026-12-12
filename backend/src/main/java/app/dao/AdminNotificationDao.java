package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.AdminNotification;

public interface AdminNotificationDao {

	List<AdminNotification> getAllNotifications(
	        String status,
	        String targetAudience,
	        String regionId,
	        String notificationType,
	        String keyword);

    Optional<AdminNotification> getNotificationById(Long id);

    AdminNotification saveNotification(AdminNotification notification);

    AdminNotification updateNotification(AdminNotification notification);

    void deleteNotification(Long id);

    void updateNotificationStatus(Long id, String status);
}