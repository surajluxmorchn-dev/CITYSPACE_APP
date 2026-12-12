package app.dto;

import java.time.LocalDateTime;

import app.util.VendorCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBookingDto {

    private Long bookingId;

    @NotBlank
    private String vendorId;

    @NotNull
    private VendorCategory category;

    @NotBlank
    private String bookingStatus;

    private LocalDateTime bookingDate;
}