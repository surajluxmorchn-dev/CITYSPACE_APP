package app.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import app.entity.VendorReview;

public interface VendorReviewDao {

	VendorReview save(VendorReview review);

	Optional<VendorReview> findById(Long reviewId);

	List<VendorReview> findByVendorId(String vendorId);

	BigDecimal calculateAverageRating(String vendorId);

	Long countReviews(String vendorId);
}