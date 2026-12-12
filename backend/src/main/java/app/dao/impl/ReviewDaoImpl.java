
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.Date;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.util.StringUtils;

import app.mapper.ReviewDashboardMapper;

import app.dao.ReviewDao;
import app.dto.ReviewResponseDto;
import app.dto.StarRatingBreakdownResponse;
import app.dto.VendorStoreDetailsDto;
import app.dto.OverallVendorRatingDto;
import app.dto.ReviewDashboardResponse;
import app.dto.ReviewFilterRequest;
import app.dto.ReviewResponse;
import app.mapper.ReviewVendorRowMapper;
import app.mapper.VendorStoreDetailsRowMapper;
import app.mapper.OverallVendorRatingRowMapper;

@Repository
public class ReviewDaoImpl implements ReviewDao {
private final JdbcTemplate jdbcTemplate;
private final ReviewVendorRowMapper reviewRowMapper;
private final VendorStoreDetailsRowMapper vendorStoreDetailsRowMapper;
private final OverallVendorRatingRowMapper overallVendorRatingRowMapper;
private final ReviewDashboardMapper reviewDashboardMapper;

private final RowMapper<ReviewResponse> reviewMapper = (rs, rowNum) -> {
    ReviewResponse response = new ReviewResponse();

    response.setReviewId(rs.getString("review_id"));
    response.setEventId(rs.getString("event_id"));
    response.setCategory(rs.getString("category"));
    response.setCategoryName(rs.getString("category_name"));
    response.setUserId(rs.getString("user_id"));
    response.setUserName(rs.getString("user_name"));
    response.setRating(rs.getObject("rating", Double.class));
    response.setReviewComment(rs.getString("review_comment"));
    response.setStatus(rs.getString("status"));
    response.setReplyComment(rs.getString("reply_comment"));

    if (rs.getTimestamp("created_at") != null) {
        response.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    return response;
};
    
    @Value("${review.getVendorStoreDetails}")
    private String getVendorStoreDetailsSql;

    @Value("${review.getReviews}")
    private String getReviewsSql;

    @Value("${review.replyToReview}")
    private String replyToReviewSql;

    @Value("${review.getOverallVendorRating}")
    private String getOverallVendorRatingSql;
	
	
	@Value("${review.getDashboard}")
    private String getDashboardQuery;

    @Value("${review.getStarRatingBreakdown}")
    private String getStarRatingBreakdownQuery;

    @Value("${review.getReviews}")
    private String getReviewsQuery;

    @Value("${review.getReviewCount}")
    private String getReviewCountQuery;

    @Value("${review.getReviewById}")
    private String getReviewByIdQuery;

    @Value("${review.updateReview}")
    private String updateReviewQuery;

    public ReviewDaoImpl(
            JdbcTemplate jdbcTemplate,
            ReviewVendorRowMapper reviewRowMapper,
            VendorStoreDetailsRowMapper vendorStoreDetailsRowMapper,
            OverallVendorRatingRowMapper overallVendorRatingRowMapper,
            ReviewDashboardMapper reviewDashboardMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.reviewRowMapper = reviewRowMapper;
        this.vendorStoreDetailsRowMapper = vendorStoreDetailsRowMapper;
        this.overallVendorRatingRowMapper = overallVendorRatingRowMapper;
        this.reviewDashboardMapper = reviewDashboardMapper;
    }

    @Override
    public VendorStoreDetailsDto getVendorStoreDetails(String eventId) {

        List<VendorStoreDetailsDto> result = jdbcTemplate.query(
                getVendorStoreDetailsSql,
                vendorStoreDetailsRowMapper,
                eventId
        );

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<ReviewResponseDto> getReviews(String eventId) {

        return jdbcTemplate.query(
                getReviewsSql,
                reviewRowMapper,
                eventId
        );
    }

    @Override
    public int replyToReview(
            String reviewId,
            String eventId,
            String reply) {

        return jdbcTemplate.update(
                replyToReviewSql,
                reply,
                reviewId,
                eventId
        );
    }

    @Override
    public OverallVendorRatingDto getOverallVendorRating(
            String vendorId) {

        return jdbcTemplate.queryForObject(
                getOverallVendorRatingSql,
                overallVendorRatingRowMapper,
                vendorId,
                vendorId
        );
    }
	
	
    @Override
    public ReviewDashboardResponse getReviewDashboard(
            ReviewFilterRequest request) {

        String category = getCategory(request);

        List<ReviewDashboardResponse> result = jdbcTemplate.query(
                getDashboardQuery,
                (rs, rowNum) -> reviewDashboardMapper.mapDashboard(rs),
                category,
                category
        );

        return result.isEmpty() ? null : result.get(0);
    }


    // ==========================================
    // 2. GET STAR RATING BREAKDOWN
    // ==========================================

    @Override
    public List<StarRatingBreakdownResponse> getStarRatingBreakdown(
            ReviewFilterRequest request) {

        String category = getCategory(request);

        return jdbcTemplate.query(
                getStarRatingBreakdownQuery,
                reviewDashboardMapper.starRatingBreakdownMapper(),
                category, category,
                category, category,
                category
        );
    }


    // ==========================================
    // 3. GET FILTERED AND PAGINATED REVIEWS
    // ==========================================

    @Override
    public List<ReviewResponse> getReviews(
            ReviewFilterRequest request) {

        Object[] filterParams = getFilterParameters(request);

        int page = request.getPage() != null
                ? request.getPage()
                : 0;

        int size = request.getSize() != null
                ? request.getSize()
                : 10;

        long offset = (long) page * size;

        Object[] queryParams = new Object[filterParams.length + 2];

        System.arraycopy(
                filterParams,
                0,
                queryParams,
                0,
                filterParams.length
        );

        queryParams[filterParams.length] = size;
        queryParams[filterParams.length + 1] = offset;

        return jdbcTemplate.query(
                getReviewsQuery,
                reviewMapper,
                queryParams
        );
    }


    // ==========================================
    // 4. GET TOTAL FILTERED REVIEW COUNT
    // ==========================================

    @Override
    public Long getReviewCount(
            ReviewFilterRequest request) {

        Object[] params = getFilterParameters(request);

        Long count = jdbcTemplate.queryForObject(
                getReviewCountQuery,
                Long.class,
                params
        );

        return count != null ? count : 0L;
    }


    // ==========================================
    // 5. GET INDIVIDUAL REVIEW DETAILS
    // ==========================================

    @Override
    public ReviewResponse getReviewById(String reviewId) {

        try {

            return jdbcTemplate.queryForObject(
                    getReviewByIdQuery,
                    reviewMapper,
                    reviewId
            );

        } catch (EmptyResultDataAccessException ex) {

            return null;
        }
    }


    // ==========================================
    // 6. UPDATE REVIEW STATUS AND ADMIN REPLY
    // ==========================================

    @Override
    public int updateReview(
            String reviewId,
            String status,
            String replyComment) {

        return jdbcTemplate.update(
                updateReviewQuery,
                status,
                replyComment,
                reviewId
        );
    }


    // ==========================================
    // COMMON CATEGORY HANDLING
    // ==========================================

    private String getCategory(ReviewFilterRequest request) {

        return request != null && StringUtils.hasText(request.getCategory())
                ? request.getCategory().trim().toUpperCase()
                : null;
    }


    // ==========================================
    // COMMON REVIEW FILTER PARAMETERS
    // ==========================================

    private Object[] getFilterParameters(
            ReviewFilterRequest request) {

        String category = getCategory(request);

        Integer rating = request.getRating();

        String status = StringUtils.hasText(request.getStatus())
                ? request.getStatus().trim().toUpperCase()
                : null;

        Date startDate = request.getStartDate() != null
                ? Date.valueOf(request.getStartDate())
                : null;

        Date endDate = request.getEndDate() != null
                ? Date.valueOf(request.getEndDate())
                : null;

        String search = StringUtils.hasText(request.getSearch())
                ? request.getSearch().trim()
                : null;

        return new Object[] {

                category,
                category,

                rating,
                rating,

                status,
                status,

                startDate,
                startDate,

                endDate,
                endDate,

                search,
                search,
                search
        };
    }



	

}
