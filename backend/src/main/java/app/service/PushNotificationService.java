package app.service;

import java.util.List;

import app.dto.PushNotificationRequest;
import app.dto.PushNotificationResponse;

public interface PushNotificationService {

    // Get all push notifications
	
    List<PushNotificationResponse> getAllNotifications();

    // Get push notification by ID
    
    PushNotificationResponse getNotificationById(Long id);

    // Create push notification
    
    Long createNotification(PushNotificationRequest request);

    // Update push notification
    
    boolean updateNotification(
            Long id,
            PushNotificationRequest request);

    // Delete push notification
    
    boolean deleteNotification(Long id);

    // Search and filter push notifications
    
    List<PushNotificationResponse> searchNotifications(
            String keyword,
            String status,
            String region,
            String state);

    // Dashboard statistics
    
    int getTotalNotifications();

    int getSentNotifications();

    int getScheduledNotifications();

    int getActiveNotifications();
}