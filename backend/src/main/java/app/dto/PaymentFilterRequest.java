package app.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;

import lombok.Data;

@Data
public class PaymentFilterRequest {

    // Search filters
    @Size(max = 100, message = "Search must not exceed 100 characters")
    private String search;

    // Payment filters
    @Pattern(
        regexp = "^(SUCCESS|FAILED|PENDING)?$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Payment status must be SUCCESS, FAILED, or PENDING"
    )
    private String paymentStatus;

    @Pattern(
        regexp = "^(UPI|PHONEPE|CREDIT_CARD|DEBIT_CARD|NET_BANKING|WALLET|OTHER)?$",
        flags = Pattern.Flag.CASE_INSENSITIVE,
        message = "Invalid payment type"
    )
    private String paymentType;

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
    @Pattern(
        regexp = "^(paymentDate|amount|paymentStatus|paymentId)$",
        message = "Invalid sorting field"
    )
    private String sortBy = "paymentDate";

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