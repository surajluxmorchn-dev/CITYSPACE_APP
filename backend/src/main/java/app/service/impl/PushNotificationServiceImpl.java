
package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.PushNotificationDao;
import app.dto.PushNotificationRequest;
import app.dto.PushNotificationResponse;
import app.entity.PushNotification;
import app.service.PushNotificationService;

@Service
public class PushNotificationServiceImpl
        implements PushNotificationService {

    @Autowired
    private PushNotificationDao pushNotificationDao;

    @Override
    public List<PushNotificationResponse> getAllNotifications() {

        return pushNotificationDao.getAllNotifications()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PushNotificationResponse getNotificationById(Long id) {

        PushNotification notification =
                pushNotificationDao.getNotificationById(id);

        if (notification == null) {
            throw new RuntimeException(
                    "Push notification not found with ID: " + id);
        }

        return convertToResponse(notification);
    }

    @Override
    public Long createNotification(PushNotificationRequest request) {

        PushNotification notification = convertToEntity(request);

        if (notification.getStatus() == null
                || notification.getStatus().isBlank()) {
            notification.setStatus("Draft");
        }

        if (notification.getCampaignName() == null
                || notification.getCampaignName().isBlank()) {
            throw new IllegalArgumentException(
                    "Campaign name is required");
        }

        notification.setDeliveryCount(0);

        return pushNotificationDao.createNotification(notification);
    }

    @Override
    public boolean updateNotification(
            Long id, PushNotificationRequest request) {

        PushNotification existing =
                pushNotificationDao.getNotificationById(id);

        if (existing == null) {
            throw new RuntimeException(
                    "Push notification not found with ID: " + id);
        }

        PushNotification notification = convertToEntity(request);

        if (notification.getCampaignName() == null
                || notification.getCampaignName().isBlank()) {
            throw new IllegalArgumentException(
                    "Campaign name is required");
        }

        return pushNotificationDao.updateNotification(id, notification) > 0;
    }

    @Override
    public boolean deleteNotification(Long id) {

        PushNotification existing =
                pushNotificationDao.getNotificationById(id);

        if (existing == null) {
            throw new RuntimeException(
                    "Push notification not found with ID: " + id);
        }

        return pushNotificationDao.deleteNotification(id) > 0;
    }

    @Override
    public List<PushNotificationResponse> searchNotifications(
            String keyword,
            String status,
            String region,
            String state) {

        return pushNotificationDao.searchNotifications(
                keyword, status, region, state)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public int getTotalNotifications() {
        return pushNotificationDao.getTotalNotifications();
    }

    @Override
    public int getSentNotifications() {
        return pushNotificationDao.getSentNotifications();
    }

    @Override
    public int getScheduledNotifications() {
        return pushNotificationDao.getScheduledNotifications();
    }

    @Override
    public int getActiveNotifications() {
        return pushNotificationDao.getActiveNotifications();
    }

    private PushNotification convertToEntity(
            PushNotificationRequest request) {

        PushNotification notification = new PushNotification();

        notification.setCampaignName(request.getCampaignName());
        notification.setDescription(request.getDescription());
        notification.setAudience(request.getAudience());
        notification.setTriggerType(request.getTriggerType());
        notification.setScheduledAt(request.getScheduledAt());
        notification.setStatus(request.getStatus());
        notification.setCity(request.getCity());
        notification.setRegion(request.getRegion());
        notification.setState(request.getState());

        return notification;
    }

    private PushNotificationResponse convertToResponse(
            PushNotification notification) {

        PushNotificationResponse response =
                new PushNotificationResponse();

        response.setId(notification.getId());
        response.setCampaignName(notification.getCampaignName());
        response.setDescription(notification.getDescription());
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
