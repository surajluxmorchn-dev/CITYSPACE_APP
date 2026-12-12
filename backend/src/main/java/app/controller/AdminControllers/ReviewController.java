package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.ReviewFilterRequest;
import app.dto.ReviewListResponse;
import app.dto.ReviewResponse;
import app.dto.ReviewUpdateRequest;
import app.service.ReviewService;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/reviews")
@Validated
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // ==========================================
    // 1. GET REVIEWS WITH DASHBOARD AND FILTERS
    // ==========================================

    @GetMapping
    public ResponseEntity<ReviewListResponse> getReviews(
            @Valid @ModelAttribute ReviewFilterRequest request) {

        ReviewListResponse response = reviewService.getReviews(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 2. GET INDIVIDUAL REVIEW DETAILS
    // ==========================================

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> getReviewById(
            @PathVariable String reviewId) {

        ReviewResponse response = reviewService.getReviewById(reviewId);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // 3. UPDATE REVIEW STATUS AND ADMIN REPLY
    // ==========================================

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable String reviewId,
            @Valid @RequestBody ReviewUpdateRequest request) {

        ReviewResponse response = reviewService.updateReview(reviewId, request);

        return ResponseEntity.ok(response);
    }
}