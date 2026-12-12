package app.service;

import java.util.List;
import java.util.Map;

import app.dto.SmsNotificationRequest;
import app.dto.SmsNotificationResponse;

public interface SmsNotificationService {

    List<SmsNotificationResponse> getAllNotifications();

    SmsNotificationResponse getNotificationById(Long id);

    Long createNotification(SmsNotificationRequest request);

    void updateNotification(Long id, SmsNotificationRequest request);

    void deleteNotification(Long id);

    List<SmsNotificationResponse> searchNotifications(
            String keyword, String audience, String status, String city);

    Map<String, Integer> getStatistics();
}