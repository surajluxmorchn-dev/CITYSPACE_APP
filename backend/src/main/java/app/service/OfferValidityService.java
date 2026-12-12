package app.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import app.dto.*;
import app.util.*;

public interface OfferValidityService {

    List<ValidityResponseDTO> getValidityCampaigns(CampaignFilterDTO filter);

    ValiditySummaryDTO getValiditySummary();

    void updateValidity(CampaignType type, Long referenceId, ValidityRequestDTO request, String adminId);

    int refreshValidity();

    List<CampaignStatusHistoryDTO> getStatusHistory(Long campaignId);
}
