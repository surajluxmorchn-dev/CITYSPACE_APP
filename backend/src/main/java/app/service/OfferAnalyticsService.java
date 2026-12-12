package app.service;

import java.time.LocalDateTime;
import java.util.List;

import app.dto.CampaignInteractionRequestDTO;
import app.dto.CampaignPerformanceDTO;
import app.dto.MonthlyGrowthDTO;
import app.dto.OfferAnalyticsDTO;
import app.dto.RedemptionResponseDTO;
import app.util.CampaignType;

public interface OfferAnalyticsService {

    OfferAnalyticsDTO getOfferAnalytics(LocalDateTime from, LocalDateTime until);

    List<CampaignPerformanceDTO> getCampaignPerformance(LocalDateTime from, LocalDateTime until, CampaignType type);

    List<RedemptionResponseDTO> getRedemptionReport(LocalDateTime from, LocalDateTime until, CampaignType type, int page, int size);

    MonthlyGrowthDTO getMonthlyGrowth(CampaignType type);

    String exportAnalytics(LocalDateTime from, LocalDateTime until, CampaignType type);

    void recordInteraction(CampaignInteractionRequestDTO request, String userId);
}
