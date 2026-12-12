package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class ReviewListResponse {

    // Dashboard summary
    private ReviewDashboardResponse dashboard;

    // Paginated review records
    private List<ReviewResponse> reviews;

    // Pagination details
    private Integer currentPage;

    private Integer pageSize;

    private Long totalElements;

    private Integer totalPages;

    private Boolean hasNext;

    private Boolean hasPrevious;

}