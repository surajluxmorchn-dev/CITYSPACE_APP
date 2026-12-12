package app.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class ReviewDashboardResponse {

    private BigDecimal averageRating;

    private Long totalReviews;

    private Long pendingReviews;

    private List<StarRatingBreakdownResponse>
            starRatingBreakdown;
}