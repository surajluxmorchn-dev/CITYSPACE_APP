package app.dto;

import app.util.BlockDuration;
import app.util.BlockReason;
import app.util.VendorCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBlockRequestDto {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotNull(message = "Vendor category is required")
    private VendorCategory category;

    @NotNull(message = "Admin ID is required")
    @Positive(message = "Admin ID must be positive")
    private Long adminId;

    @NotNull(message = "Block reason is required")
    private BlockReason reason;

    @NotNull(message = "Block duration is required")
    private BlockDuration duration;

    @Size(max = 1000)
    private String internalNotes;

    private boolean hideListings = true;

    private boolean stopNewBooking = true;

    private boolean holdPendingPayouts = true;

    private boolean sendEmails;
}