package app.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Data;

@Data
public class SuccessfulPaymentFilterRequest {

    // Date range filters
    private LocalDate startDate;

    private LocalDate endDate;

    // Pagination
    @Min(value = 0, message = "Page number cannot be negative")
    private Integer page = 0;

    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size cannot exceed 100")
    private Integer size = 10;

    // Sorting
    @NotBlank(message = "Sort field is required")
    @Pattern(
        regexp = "^(paymentDate|amount|paymentId)$",
        message = "Invalid sorting field"
    )
    private String sortBy = "paymentDate";

    @NotBlank(message = "Sort direction is required")
    @Pattern(
        regexp = "^(ASC|DESC)$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Sort direction must be ASC or DESC"
    )
    private String sortDirection = "DESC";

    // Date range validation
    @AssertTrue(message = "Start date must be before or equal to end date")
    public boolean isValidDateRange() {

        if (startDate == null || endDate == null) {
            return true;
        }

        return !startDate.isAfter(endDate);
    }
}