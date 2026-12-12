package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class CouponValidationRequestDTO {

    @NotBlank(message = "Coupon code is required")
    @Pattern(
        regexp = "^[A-Za-z0-9_-]{3,50}$",
        message = "Invalid coupon code format"
    )
    private String couponCode;

    @NotBlank(message = "Booking ID is required")
    @Size(
        max = 255,
        message = "Invalid booking ID"
    )
    private String bookingId;
}