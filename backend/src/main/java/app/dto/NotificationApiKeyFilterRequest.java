package app.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class NotificationApiKeyFilterRequest {

    // Search validation
    @Size(max = 100, message = "Search must not exceed 100 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9 ._-]*$",
        message = "Search contains invalid characters"
    )
    private String search;

    // Filters
    private String channel;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;

    // Sorting
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";

    // Pagination
    private Integer page = 0;
    private Integer size = 10;
}