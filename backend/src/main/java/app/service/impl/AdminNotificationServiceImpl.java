package app.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import app.dao.AdminNotificationDao;
import app.dto.AdminNotificationRequest;
import app.dto.AdminNotificationResponse;
import app.entity.AdminNotification;
import app.exception.ResourceNotFoundException;
import app.service.AdminNotificationService;

@Service
@Transactional
public class AdminNotificationServiceImpl implements AdminNotificationService {

    private final AdminNotificationDao notificationDao;

    public AdminNotificationServiceImpl(AdminNotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminNotificationResponse> getAllNotifications(
            String status,
            String targetAudience,
            String regionId,
            String notificationType,
            String keyword) {

        return notificationDao.getAllNotifications(
                        status,
                        targetAudience,
                        regionId,
                        notificationType,
                        keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminNotificationResponse getNotificationById(Long id) {

        AdminNotification notification = notificationDao.getNotificationById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + id));

        return mapToResponse(notification);
    }

    @Override
    public AdminNotificationResponse createNotification(AdminNotificationRequest request) {

        validateRequest(request);

        AdminNotification notification = new AdminNotification();

        notification.setTitle(request.getTitle().trim());
        notification.setMessage(request.getMessage().trim());
        notification.setTargetAudience(request.getTargetAudience().trim());
        notification.setRegionId(request.getRegionId());
        notification.setNotificationType(
                request.getNotificationType() == null
                        ? "GENERAL" : request.getNotificationType().trim());

        notification.setStatus(
                request.getStatus() == null || request.getStatus().isBlank()
                        ? "DRAFT" : request.getStatus().trim().toUpperCase());

        notification.setScheduledAt(request.getScheduledAt());

        AdminNotification saved = notificationDao.saveNotification(notification);

        return mapToResponse(saved);
    }

    @Override
    public AdminNotificationResponse updateNotification(
            Long id, AdminNotificationRequest request) {

        validateRequest(request);

        AdminNotification notification = notificationDao.getNotificationById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + id));

        if ("SENT".equalsIgnoreCase(notification.getStatus())) {
            throw new IllegalArgumentException(
                    "Sent notifications cannot be updated");
        }

        notification.setTitle(request.getTitle().trim());
        notification.setMessage(request.getMessage().trim());
        notification.setTargetAudience(request.getTargetAudience().trim());
        notification.setRegionId(request.getRegionId());
        notification.setNotificationType(
                request.getNotificationType() == null
                        ? "GENERAL" : request.getNotificationType().trim());

        notification.setStatus(
                request.getStatus() == null || request.getStatus().isBlank()
                        ? notification.getStatus()
                        : request.getStatus().trim().toUpperCase());

        notification.setScheduledAt(request.getScheduledAt());

        notificationDao.updateNotification(notification);

        return getNotificationById(id);
    }

    @Override
    public void deleteNotification(Long id) {

        notificationDao.getNotificationById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + id));

        notificationDao.deleteNotification(id);
    }

    @Override
    public void updateNotificationStatus(Long id, String status) {

        notificationDao.getNotificationById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + id));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Notification status is required");
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!List.of("DRAFT", "SCHEDULED", "SENT", "CANCELLED")
                .contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid notification status");
        }

        notificationDao.updateNotificationStatus(id, normalizedStatus);
    }

    private void validateRequest(AdminNotificationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Notification request is required");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Notification title is required");
        }

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            throw new IllegalArgumentException("Notification message is required");
        }

        if (request.getTargetAudience() == null
                || request.getTargetAudience().isBlank()) {
            throw new IllegalArgumentException("Target audience is required");
        }
    }

    private AdminNotificationResponse mapToResponse(AdminNotification notification) {

        AdminNotificationResponse response = new AdminNotificationResponse();

        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setTargetAudience(notification.getTargetAudience());
        response.setRegionId(notification.getRegionId());
        response.setNotificationType(notification.getNotificationType());
        response.setStatus(notification.getStatus());
        response.setMediaUrl(notification.getMediaUrl());
        response.setScheduledAt(notification.getScheduledAt());
        response.setSentAt(notification.getSentAt());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());

        return response;
    }

	@Override
	public AdminNotificationResponse uploadNotificationMedia(Long id, MultipartFile file) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
}