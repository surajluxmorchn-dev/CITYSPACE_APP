package app.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

import lombok.Data;

@Data
public class ReviewFilterRequest {

    // CATEGORY FILTER

    @Pattern(
        regexp = "(?i)EVENT|DINING|STORE|PLAY|ACTIVITIES",
        message = "Invalid review category"
    )
    private String category;

    // RATING FILTER

    @Min(
        value = 1,
        message = "Rating must be at least 1"
    )
    @Max(
        value = 5,
        message = "Rating must not exceed 5"
    )
    private Integer rating;

    // STATUS FILTER

    @Pattern(
        regexp = "(?i)PENDING|APPROVED|REJECTED",
        message = "Invalid review status"
    )
    private String status;

    // DATE FILTER

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    // SEARCH FILTER

    private String search;

    // PAGINATION

    @Min(value = 0)
    private Integer page = 0;

    @Min(value = 1)
    @Max(value = 100)
    private Integer size = 10;
}