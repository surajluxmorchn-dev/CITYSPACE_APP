package app.dto;

import lombok.Data;

@Data
public class ValiditySummaryDTO {

    private Long totalCampaigns;

    private Long activeCampaigns;

    private Long inactiveCampaigns;

    private Long scheduledCampaigns;

    private Long expiredCampaigns;

    private Long pausedCampaigns;

    private Long completedCampaigns;

    private Long exhaustedCampaigns;
}