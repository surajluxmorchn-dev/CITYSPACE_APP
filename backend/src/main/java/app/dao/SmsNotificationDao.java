package app.dao;

import java.util.List;

import app.entity.SmsNotification;

public interface SmsNotificationDao {

    List<SmsNotification> getAllNotifications();

    SmsNotification getNotificationById(Long id);

    Long createNotification(SmsNotification notification);

    int updateNotification(Long id, SmsNotification notification);

    int deleteNotification(Long id);

    List<SmsNotification> searchNotifications(
            String keyword, String audience, String status, String city);

    int getTotalNotifications();

    int getActiveNotifications();

    int getInactiveNotifications();
}