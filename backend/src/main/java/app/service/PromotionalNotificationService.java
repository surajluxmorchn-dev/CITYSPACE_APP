package app.service;

import java.util.List;
import java.util.Map;

import app.dto.PromotionalNotificationRequest;
import app.dto.PromotionalNotificationResponse;

public interface PromotionalNotificationService {

    List<PromotionalNotificationResponse> getAllPromotions();

    PromotionalNotificationResponse getPromotionById(Long id);

    Long createPromotion(PromotionalNotificationRequest request);

    boolean updatePromotion(Long id,
            PromotionalNotificationRequest request);

    boolean deletePromotion(Long id);

    List<PromotionalNotificationResponse> searchPromotions(
            String keyword,
            String audience,
            String status,
            String city);

    Map<String, Integer> getStatistics();
}