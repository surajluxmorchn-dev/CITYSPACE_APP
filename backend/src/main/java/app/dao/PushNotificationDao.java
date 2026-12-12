
package app.dao;

import java.util.List;

import app.entity.PushNotification;

public interface PushNotificationDao {

    List<PushNotification> getAllNotifications();

    PushNotification getNotificationById(Long id);

    Long createNotification(PushNotification notification);

    int updateNotification(Long id, PushNotification notification);

    int deleteNotification(Long id);

    List<PushNotification> searchNotifications(
            String keyword,
            String status,
            String region,
            String state);
    
    int getTotalNotifications();

    int getSentNotifications();

    int getScheduledNotifications();

    int getActiveNotifications();
}
