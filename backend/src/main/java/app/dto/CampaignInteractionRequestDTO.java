package app.dto;

import app.util.InteractionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CampaignInteractionRequestDTO {

    @NotNull(message = "Campaign ID is required")
    @Positive(message = "Campaign ID must be positive")
    private Long campaignId;

    @Size(
        max = 100,
        message = "Session ID cannot exceed 100 characters"
    )
    private String sessionId;

    @NotNull(message = "Interaction type is required")
    private InteractionType interactionType;
}