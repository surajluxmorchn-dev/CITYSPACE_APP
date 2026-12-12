package app.dto;

import java.time.LocalDateTime;

import app.util.CampaignStatus;

import lombok.Data;

@Data
public class CampaignStatusHistoryDTO {

    private Long historyId;

    private Long campaignId;

    private CampaignStatus previousStatus;

    private CampaignStatus newStatus;

    private String reason;

    private String changedBy;

    private LocalDateTime changedAt;
}