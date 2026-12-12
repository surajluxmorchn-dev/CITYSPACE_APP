package app.dao;

import java.util.List;

import app.dto.OverallVendorRatingDto;
import app.dto.ReviewDashboardResponse;
import app.dto.ReviewFilterRequest;
import app.dto.ReviewResponse;
import app.dto.ReviewResponseDto;
import app.dto.StarRatingBreakdownResponse;
import app.dto.VendorStoreDetailsDto;

public interface ReviewDao {

    // ==========================================
    // VENDOR REVIEW MANAGEMENT
    // ==========================================

    VendorStoreDetailsDto getVendorStoreDetails(
            String eventId
    );

    List<ReviewResponseDto> getReviews(
            String eventId
    );

    int replyToReview(
            String reviewId,
            String eventId,
            String reply
    );

    OverallVendorRatingDto getOverallVendorRating(
            String vendorId
    );

    // ==========================================
    // ADMIN REVIEW MANAGEMENT
    // ==========================================

    ReviewDashboardResponse getReviewDashboard(
            ReviewFilterRequest request
    );

    List<StarRatingBreakdownResponse> getStarRatingBreakdown(
            ReviewFilterRequest request
    );

    List<ReviewResponse> getReviews(
            ReviewFilterRequest request
    );

    Long getReviewCount(
            ReviewFilterRequest request
    );

    ReviewResponse getReviewById(
            String reviewId
    );

    int updateReview(
            String reviewId,
            String status,
            String replyComment
    );
}