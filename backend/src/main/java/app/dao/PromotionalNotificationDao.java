package app.dao;

import java.util.List;

import app.entity.PromotionalNotification;

public interface PromotionalNotificationDao {

    List<PromotionalNotification> getAllPromotions();

    PromotionalNotification getPromotionById(Long id);

    Long createPromotion(PromotionalNotification notification);

    boolean updatePromotion(Long id,
            PromotionalNotification notification);

    boolean deletePromotion(Long id);

    List<PromotionalNotification> searchPromotions(
            String keyword,
            String audience,
            String status,
            String city);

    int getTotalPromotions();

    int getActivePromotions();

    int getExpiredPromotions();

    int getUpcomingPromotions();
}