
package app.dao.impl;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorReviewDao;
import app.entity.VendorReview;
import app.mapper.ApplicationMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class VendorReviewDaoImpl implements VendorReviewDao {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Value("${vendor.review.insert}")
	private String insertQuery;

	@Value("${vendor.review.findById}")
	private String findByIdQuery;

	@Value("${vendor.review.findByVendorId}")
	private String findByVendorIdQuery;

	@Value("${vendor.review.averageRating}")
	private String averageRatingQuery;

	@Value("${vendor.review.count}")
	private String countQuery;

	@Override
	@Transactional
	public VendorReview save(VendorReview review) {

		if (review.getReviewId() != null) {
			throw new IllegalArgumentException("Review already has an ID");
		}

		if (review.getVendorId() == null || review.getVendorId().isBlank() || review.getCategory() == null
				|| review.getCustomerId() == null) {

			throw new IllegalArgumentException("Vendor ID, category and customer ID are required");
		}

		if (review.getRatings() == null || review.getRatings() < 1 || review.getRatings() > 5) {

			throw new IllegalArgumentException("Rating must be between 1 and 5");
		}

		if (review.getReviewDate() == null) {
			review.setReviewDate(LocalDateTime.now());
		}

		GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

		int updated = jdbcTemplate.update(connection -> {

			PreparedStatement ps = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);

			ps.setString(1, review.getVendorId());
			ps.setString(2, review.getCategory().name());
			ps.setLong(3, review.getCustomerId());
			ps.setInt(4, review.getRatings());
			ps.setString(5, review.getReviewComment());

			ps.setTimestamp(6, Timestamp.valueOf(review.getReviewDate()));

			return ps;

		}, keyHolder);

		if (updated != 1 || keyHolder.getKey() == null) {
			throw new IllegalStateException("Failed to save vendor review");
		}

		review.setReviewId(keyHolder.getKey().longValue());

		return review;
	}

	@Override
	public Optional<VendorReview> findById(Long reviewId) {

		return jdbcTemplate.query(findByIdQuery, ApplicationMapper.REVIEW, reviewId).stream().findFirst();
	}

	@Override
	public List<VendorReview> findByVendorId(String vendorId) {

		return jdbcTemplate.query(findByVendorIdQuery, ApplicationMapper.REVIEW, vendorId);
	}

	@Override
	public BigDecimal calculateAverageRating(String vendorId) {

		BigDecimal average = jdbcTemplate.queryForObject(averageRatingQuery, BigDecimal.class, vendorId);

		return average == null ? BigDecimal.ZERO : average;
	}

	@Override
	public Long countReviews(String vendorId) {

		Long count = jdbcTemplate.queryForObject(countQuery, Long.class, vendorId);

		return count == null ? 0L : count;
	}
}
