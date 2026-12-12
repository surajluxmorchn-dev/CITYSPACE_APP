package app.service.impl;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.SmsNotificationDao;
import app.dto.SmsNotificationRequest;
import app.dto.SmsNotificationResponse;
import app.entity.SmsNotification;
import app.service.SmsNotificationService;

@Service
@Transactional
public class SmsNotificationServiceImpl implements SmsNotificationService {

    @Autowired
    private SmsNotificationDao notificationDao;

    @Override
    public List<SmsNotificationResponse> getAllNotifications() {
        return notificationDao.getAllNotifications()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SmsNotificationResponse getNotificationById(Long id) {

        SmsNotification notification = notificationDao.getNotificationById(id);

        if (notification == null) {
            throw new IllegalArgumentException(
                    "SMS notification not found with ID: " + id);
        }

        return convertToResponse(notification);
    }

    @Override
    public Long createNotification(SmsNotificationRequest request) {

        validateRequest(request);

        SmsNotification notification = convertToEntity(request);

        if (notification.getStatus() == null ||
                notification.getStatus().isBlank()) {
            notification.setStatus("Active");
        }

        if (notification.getDeliveryCount() == null) {
            notification.setDeliveryCount(0);
        }

        return notificationDao.createNotification(notification);
    }

    @Override
    public void updateNotification(Long id, SmsNotificationRequest request) {

        if (notificationDao.getNotificationById(id) == null) {
            throw new IllegalArgumentException(
                    "SMS notification not found with ID: " + id);
        }

        validateRequest(request);

        SmsNotification notification = convertToEntity(request);

        if (notification.getStatus() == null ||
                notification.getStatus().isBlank()) {
            notification.setStatus("Active");
        }

        if (notification.getDeliveryCount() == null) {
            notification.setDeliveryCount(0);
        }

        notificationDao.updateNotification(id, notification);
    }

    @Override
    public void deleteNotification(Long id) {

        if (notificationDao.getNotificationById(id) == null) {
            throw new IllegalArgumentException(
                    "SMS notification not found with ID: " + id);
        }

        notificationDao.deleteNotification(id);
    }

    @Override
    public List<SmsNotificationResponse> searchNotifications(
            String keyword, String audience, String status, String city) {

        return notificationDao.searchNotifications(
                        keyword, audience, status, city)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Integer> getStatistics() {

        Map<String, Integer> statistics = new LinkedHashMap<>();

        statistics.put("totalNotifications",
                notificationDao.getTotalNotifications());

        statistics.put("activeNotifications",
                notificationDao.getActiveNotifications());

        statistics.put("inactiveNotifications",
                notificationDao.getInactiveNotifications());

        return statistics;
    }

    private void validateRequest(SmsNotificationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getCampaignName() == null ||
                request.getCampaignName().isBlank()) {
            throw new IllegalArgumentException("Campaign name is required");
        }

        if (request.getMessage() == null ||
                request.getMessage().isBlank()) {
            throw new IllegalArgumentException("SMS message is required");
        }

        if (request.getDeliveryCount() != null &&
                request.getDeliveryCount() < 0) {
            throw new IllegalArgumentException(
                    "Delivery count cannot be negative");
        }
    }

    private SmsNotification convertToEntity(SmsNotificationRequest request) {

        SmsNotification notification = new SmsNotification();

        notification.setCampaignName(request.getCampaignName());
        notification.setMessage(request.getMessage());
        notification.setAudience(request.getAudience());
        notification.setTriggerType(request.getTriggerType());
        notification.setScheduledAt(request.getScheduledAt());
        notification.setDeliveryCount(request.getDeliveryCount());
        notification.setStatus(request.getStatus());
        notification.setCity(request.getCity());
        notification.setRegion(request.getRegion());
        notification.setState(request.getState());

        return notification;
    }

    private SmsNotificationResponse convertToResponse(
            SmsNotification notification) {

        SmsNotificationResponse response = new SmsNotificationResponse();

        response.setId(notification.getId());
        response.setCampaignName(notification.getCampaignName());
        response.setMessage(notification.getMessage());
        response.setAudience(notification.getAudience());
        response.setTriggerType(notification.getTriggerType());
        response.setScheduledAt(notification.getScheduledAt());
        response.setDeliveryCount(notification.getDeliveryCount());
        response.setStatus(notification.getStatus());
        response.setCity(notification.getCity());
        response.setRegion(notification.getRegion());
        response.setState(notification.getState());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());

        return response;
    }
}