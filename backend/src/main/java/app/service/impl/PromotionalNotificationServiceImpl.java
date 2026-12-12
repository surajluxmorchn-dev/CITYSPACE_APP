package app.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.PromotionalNotificationDao;
import app.dto.PromotionalNotificationRequest;
import app.dto.PromotionalNotificationResponse;
import app.entity.PromotionalNotification;
import app.service.PromotionalNotificationService;

@Service
public class PromotionalNotificationServiceImpl
        implements PromotionalNotificationService {

    private final PromotionalNotificationDao promotionalNotificationDao;

    public PromotionalNotificationServiceImpl(
            PromotionalNotificationDao promotionalNotificationDao) {
        this.promotionalNotificationDao = promotionalNotificationDao;
    }

    @Override
    public List<PromotionalNotificationResponse> getAllPromotions() {
        return promotionalNotificationDao.getAllPromotions()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PromotionalNotificationResponse getPromotionById(Long id) {

        PromotionalNotification notification =
                promotionalNotificationDao.getPromotionById(id);

        return notification == null
                ? null : convertToResponse(notification);
    }

    @Override
    @Transactional
    public Long createPromotion(PromotionalNotificationRequest request) {

        PromotionalNotification notification = convertToEntity(request);

        if (notification.getStatus() == null
                || notification.getStatus().isBlank()) {
            notification.setStatus("Active");
        }

        return promotionalNotificationDao.createPromotion(notification);
    }

    @Override
    @Transactional
    public boolean updatePromotion(
            Long id, PromotionalNotificationRequest request) {

        if (promotionalNotificationDao.getPromotionById(id) == null) {
            return false;
        }

        PromotionalNotification notification = convertToEntity(request);

        if (notification.getStatus() == null
                || notification.getStatus().isBlank()) {
            notification.setStatus("Active");
        }

        return promotionalNotificationDao.updatePromotion(id, notification);
    }

    @Override
    @Transactional
    public boolean deletePromotion(Long id) {
        return promotionalNotificationDao.deletePromotion(id);
    }

    @Override
    public List<PromotionalNotificationResponse> searchPromotions(
            String keyword,
            String audience,
            String status,
            String city) {

        return promotionalNotificationDao.searchPromotions(
                        keyword, audience, status, city)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Integer> getStatistics() {

        Map<String, Integer> statistics = new LinkedHashMap<>();

        statistics.put("totalPromotions",
                promotionalNotificationDao.getTotalPromotions());

        statistics.put("activePromotions",
                promotionalNotificationDao.getActivePromotions());

        statistics.put("expiredPromotions",
                promotionalNotificationDao.getExpiredPromotions());

        statistics.put("upcomingPromotions",
                promotionalNotificationDao.getUpcomingPromotions());

        return statistics;
    }

    private PromotionalNotification convertToEntity(
            PromotionalNotificationRequest request) {

        PromotionalNotification notification =
                new PromotionalNotification();

        notification.setCampaignName(request.getCampaignName());
        notification.setTitle(request.getTitle());
        notification.setDescription(request.getDescription());
        notification.setPromotionCode(request.getPromotionCode());
        notification.setDiscountType(request.getDiscountType());
        notification.setDiscountValue(request.getDiscountValue());
        notification.setAudience(request.getAudience());
        notification.setStartDate(request.getStartDate());
        notification.setEndDate(request.getEndDate());
        notification.setStatus(request.getStatus());
        notification.setCity(request.getCity());
        notification.setRegion(request.getRegion());
        notification.setState(request.getState());

        return notification;
    }

    private PromotionalNotificationResponse convertToResponse(
            PromotionalNotification notification) {

        PromotionalNotificationResponse response =
                new PromotionalNotificationResponse();

        response.setId(notification.getId());
        response.setCampaignName(notification.getCampaignName());
        response.setTitle(notification.getTitle());
        response.setDescription(notification.getDescription());
        response.setPromotionCode(notification.getPromotionCode());
        response.setDiscountType(notification.getDiscountType());
        response.setDiscountValue(notification.getDiscountValue());
        response.setAudience(notification.getAudience());
        response.setStartDate(notification.getStartDate());
        response.setEndDate(notification.getEndDate());
        response.setStatus(notification.getStatus());
        response.setCity(notification.getCity());
        response.setRegion(notification.getRegion());
        response.setState(notification.getState());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());

        return response;
    }
}