package app.dto;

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
public class VendorUnblockRequestDto {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotNull(message = "Vendor category is required")
    private VendorCategory category;

    @NotNull(message = "Admin ID is required")
    @Positive(message = "Admin ID must be positive")
    private Long adminId;

    @NotBlank(message = "Unblock reason is required")
    @Size(max = 1000)
    private String reason;

    @Size(max = 1000)
    private String internalNotes;

    private boolean sendEmails;
}