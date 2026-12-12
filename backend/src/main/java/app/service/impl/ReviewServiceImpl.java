package app.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


import app.dao.ReviewDao;
import app.dto.OverallVendorRatingDto;
import app.dto.ReviewDashboardResponse;
import app.dto.ReviewFilterRequest;
import app.dto.ReviewListResponse;
import app.dto.ReviewReplyRequestDto;
import app.dto.ReviewResponse;
import app.dto.ReviewUpdateRequest;
import app.dto.StarRatingBreakdownResponse;
import app.dto.VendorReviewResponseDto;
import app.service.ReviewService;
import jakarta.transaction.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;

    public ReviewServiceImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @Override
    public VendorReviewResponseDto getReviews(String eventId) {
        VendorReviewResponseDto response = new VendorReviewResponseDto();
        response.setVendorDetails(reviewDao.getVendorStoreDetails(eventId));
        response.setCustomerReviews(reviewDao.getReviews(eventId));
        return response;
    }

    @Override
    public void replyToReview(String reviewId, String eventId, ReviewReplyRequestDto requestDto) {
        String reply = requestDto != null ? requestDto.getReplyComment() : null;
        int updated = reviewDao.replyToReview(reviewId, eventId, reply);
        if (updated == 0) {
            throw new IllegalArgumentException("Review not found for reviewId=" + reviewId + ", eventId=" + eventId);
        }
    }

    @Override
    public OverallVendorRatingDto getOverallVendorRating(String vendorId) {
        return reviewDao.getOverallVendorRating(vendorId);
    }
	
	
	@Override
    public ReviewListResponse getReviews(ReviewFilterRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review filter request cannot be null"
            );
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 10;

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination values"
            );
        }

        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date"
            );
        }

        // Get dashboard summary based on selected category
        ReviewDashboardResponse dashboard =
                reviewDao.getReviewDashboard(request);

        // Get category-wise star rating breakdown
        List<StarRatingBreakdownResponse> starRatingBreakdown =
                reviewDao.getStarRatingBreakdown(request);

        dashboard.setStarRatingBreakdown(starRatingBreakdown);

        // Get filtered and paginated reviews
        List<ReviewResponse> reviews =
                reviewDao.getReviews(request);

        // Get total filtered review count
        Long totalElements =
                reviewDao.getReviewCount(request);

        if (totalElements == null) {
            totalElements = 0L;
        }

        // Calculate total pages
        int totalPages = (int) Math.ceil(
                (double) totalElements / size
        );

        // Prepare final response
        ReviewListResponse response = new ReviewListResponse();

        response.setDashboard(dashboard);
        response.setReviews(reviews);
        response.setCurrentPage(page);
        response.setPageSize(size);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);

        response.setHasNext(page + 1 < totalPages);
        response.setHasPrevious(page > 0 && page < totalPages);

        return response;
    }


    // ==========================================
    // 2. GET INDIVIDUAL REVIEW DETAILS
    // ==========================================

    @Override
    public ReviewResponse getReviewById(String reviewId) {

        if (!StringUtils.hasText(reviewId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review ID is required"
            );
        }

        ReviewResponse review =
                reviewDao.getReviewById(reviewId);

        if (review == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Review not found with ID: " + reviewId
            );
        }

        return review;
    }


    // ==========================================
    // 3. UPDATE REVIEW STATUS AND ADMIN REPLY
    // ==========================================

    @Override
    @Transactional
    public ReviewResponse updateReview(
            String reviewId,
            ReviewUpdateRequest request) {

        if (!StringUtils.hasText(reviewId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review ID is required"
            );
        }

        if (request == null) {
            throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
                    "Review update request cannot be null"
            );
        }

        String status = request.getStatus();
        String replyComment = request.getReplyComment();

        // Validate that at least one field is provided
        if (!StringUtils.hasText(status) && replyComment == null) {
            throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
                    "At least one field (status or replyComment) must be provided"
            );
        }

        // Validate status
        if (StringUtils.hasText(status)) {

            status = status.trim().toUpperCase();

            if (!status.equals("APPROVED")
                    && !status.equals("REJECTED")) {

                throw new ResponseStatusException(
                		HttpStatus.BAD_REQUEST,
                        "Invalid status. Allowed values: APPROVED, REJECTED"
                );
            }
        }

        // Validate reply comment length
        if (replyComment != null && replyComment.length() > 255) {
            throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
                    "Reply comment cannot exceed 255 characters"
            );
        }

        // Preserve NULL values for fields not supplied
        if (replyComment != null) {
            replyComment = replyComment.trim();
        }

        // Check whether review exists
        ReviewResponse existingReview =
                reviewDao.getReviewById(reviewId);

        if (existingReview == null) {
            throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
                    "Review not found with ID: " + reviewId
            );
        }

        // Update review
        int updatedRows = reviewDao.updateReview(
                reviewId,
                status,
                replyComment
        );

        if (updatedRows == 0) {
            throw new ResponseStatusException(
            		HttpStatus.BAD_REQUEST,
                    "Review could not be updated"
            );
        }

        // Return updated review details
        return reviewDao.getReviewById(reviewId);
    }
}
