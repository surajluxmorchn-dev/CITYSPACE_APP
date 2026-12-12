package app.mapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ReviewDashboardResponse;
import app.dto.StarRatingBreakdownResponse;

@Component
public class ReviewDashboardMapper {

    // ==========================================
    // REVIEW DASHBOARD MAPPER
    // ==========================================

    public ReviewDashboardResponse mapDashboard(
            ResultSet rs) throws SQLException {

        ReviewDashboardResponse response =
                new ReviewDashboardResponse();

        BigDecimal averageRating =
                rs.getBigDecimal("average_rating");

        response.setAverageRating(
                averageRating != null
                        ? averageRating
                        : BigDecimal.ZERO
        );

        response.setTotalReviews(
                rs.getLong("total_reviews")
        );

        response.setPendingReviews(
                rs.getLong("pending_reviews")
        );

        return response;
    }

    // ==========================================
    // STAR RATING BREAKDOWN MAPPER
    // ==========================================

    public RowMapper<StarRatingBreakdownResponse>
            starRatingBreakdownMapper() {

        return (rs, rowNum) -> {

            StarRatingBreakdownResponse response =
                    new StarRatingBreakdownResponse();

            response.setStarRating(
                    rs.getInt("star_rating")
            );

            response.setReviewCount(
                    rs.getLong("review_count")
            );

            Double percentage =
                    rs.getObject("percentage", Double.class);

            response.setPercentage(
                    percentage != null
                            ? percentage
                            : 0.0
            );

            return response;
        };
    }
}