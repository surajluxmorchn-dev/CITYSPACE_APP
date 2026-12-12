package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.PayoutStatus;
import app.util.VendorCategory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorEarningsDto {

    private Long earningId;

    @NotBlank
    private String vendorId;

    @NotNull
    private VendorCategory category;

    @NotNull
    @Positive
    private Long bookingId;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal grossAmount;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal commissionAmount;

    private BigDecimal netEarning;

    private PayoutStatus payoutStatus;

    private LocalDateTime earningDate;

    private LocalDateTime payoutDate;
}