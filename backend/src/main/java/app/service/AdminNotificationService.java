
package app.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.dto.AdminNotificationRequest;
import app.dto.AdminNotificationResponse;

public interface AdminNotificationService {

    List<AdminNotificationResponse> getAllNotifications(
            String status,
            String targetAudience,
            String regionId,
            String notificationType,
            String keyword);

    AdminNotificationResponse getNotificationById(Long id);

    AdminNotificationResponse createNotification(
            AdminNotificationRequest request);

    AdminNotificationResponse updateNotification(
            Long id,
            AdminNotificationRequest request);

    AdminNotificationResponse uploadNotificationMedia(
            Long id,
            MultipartFile file) throws IOException;

    void deleteNotification(Long id);

    void updateNotificationStatus(Long id, String status);
}
