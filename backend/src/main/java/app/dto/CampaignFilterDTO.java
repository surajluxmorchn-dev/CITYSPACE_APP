package app.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.util.CampaignStatus;
import app.util.CampaignType;
import app.util.DiscountType;
import app.util.PromoCampaignType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CampaignFilterDTO {

    @Size(
        max = 255,
        message = "Search keyword is too long"
    )
    private String search;

    private CampaignType campaignType;

    private DiscountType discountType;

    private PromoCampaignType promoCampaignType;

    private CampaignStatus status;

    @Size(
        max = 255,
        message = "Invalid event ID"
    )
    private String eventId;

    @DateTimeFormat(
        iso = DateTimeFormat.ISO.DATE_TIME
    )
    private LocalDateTime fromDate;

    @DateTimeFormat(
        iso = DateTimeFormat.ISO.DATE_TIME
    )
    private LocalDateTime toDate;

    @NotNull(message = "Page number is required")
    @Min(
        value = 0,
        message = "Page number cannot be negative"
    )
    private Integer page = 0;

    @NotNull(message = "Page size is required")
    @Min(
        value = 1,
        message = "Page size must be at least 1"
    )
    @Max(
        value = 100,
        message = "Page size cannot exceed 100"
    )
    private Integer size = 10;

    @NotNull(message = "Sorting field is required")
    @Pattern(
        regexp = "^(id|name|code|createdAt|updatedAt|validFrom|validUntil|discountValue|status)$",
        message = "Invalid sorting field"
    )
    private String sortBy = "createdAt";

    @NotNull(message = "Sorting direction is required")
    @Pattern(
        regexp = "(?i)^(ASC|DESC)$",
        message = "Sort direction must be ASC or DESC"
    )
    private String sortDirection = "DESC";

    // ================= DATE RANGE VALIDATION =================

    @JsonIgnore
    @AssertTrue(
        message = "To date must be after from date"
    )
    public boolean isDateRangeValid() {

        if (fromDate == null || toDate == null) {
            return true;
        }

        return toDate.isAfter(fromDate);
    }
}