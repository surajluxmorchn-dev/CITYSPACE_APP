package app.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.util.CampaignStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CampaignStatusRequestDTO {

    @NotNull(message = "Campaign status is required")
    private CampaignStatus status;

    @Size(
        max = 500,
        message = "Reason cannot exceed 500 characters"
    )
    private String reason;

    // ================= STATUS VALIDATION =================

    @JsonIgnore
    @AssertTrue(message = "Invalid manual campaign status")
    public boolean isStatusValid() {

        if (status == null) {
            return true;
        }

        return status == CampaignStatus.ACTIVE
                || status == CampaignStatus.INACTIVE
                || status == CampaignStatus.PAUSED
                || status == CampaignStatus.COMPLETED;
    }
}