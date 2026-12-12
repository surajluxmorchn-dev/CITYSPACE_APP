package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class CouponReleaseRequestDTO {

    @NotNull(message = "Redemption ID is required")
    @Positive(message = "Redemption ID must be positive")
    private Long redemptionId;

    @NotBlank(message = "Booking ID is required")
    @Size(max = 255)
    private String bookingId;

    @Size(
        max = 500,
        message = "Reason cannot exceed 500 characters"
    )
    private String reason;
}