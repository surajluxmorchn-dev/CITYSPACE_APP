package app.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class FailedPaymentFilterRequest {

    // Date filters
    private LocalDate startDate;
    private LocalDate endDate;

    // Payment filters
    private String errorCode;
    private String paymentType;

    // Pagination
    @Min(0)
    private Integer page = 0;

    @Min(1)
    @Max(100)
    private Integer size = 10;
    // Sorting
    private String sortBy = "paymentDate";
    private String sortDirection = "DESC";
}