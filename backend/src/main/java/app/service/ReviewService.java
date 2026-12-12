
package app.service;

import app.dto.OverallVendorRatingDto;
import app.dto.ReviewFilterRequest;
import app.dto.ReviewListResponse;
import app.dto.ReviewReplyRequestDto;
import app.dto.ReviewResponse;
import app.dto.ReviewUpdateRequest;
import app.dto.VendorReviewResponseDto;

public interface ReviewService {

    VendorReviewResponseDto getReviews(String eventId);

    void replyToReview(
            String reviewId,
            String eventId,
            ReviewReplyRequestDto requestDto
    );
    
    OverallVendorRatingDto getOverallVendorRating(String vendorId);
	
	
	ReviewListResponse getReviews(ReviewFilterRequest request);

    // Get individual review details
    ReviewResponse getReviewById(String reviewId);

    // Update review status and admin reply
    ReviewResponse updateReview(String reviewId, ReviewUpdateRequest request);
    
}
