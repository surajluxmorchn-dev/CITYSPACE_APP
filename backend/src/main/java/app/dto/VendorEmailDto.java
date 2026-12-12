package app.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorEmailDto {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotBlank(message = "Vendor name is required")
    private String vendorName;

    @NotBlank(message = "Vendor email is required")
    @Email(message = "Invalid email address")
    private String vendorEmail;

    @NotNull(message = "Block start date is required")
    private LocalDateTime blockStartDate;

    private LocalDateTime blockEndDate;

    private LocalDateTime unblockedDate;

    private String blockReason;
}