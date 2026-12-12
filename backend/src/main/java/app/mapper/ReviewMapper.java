package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ReviewResponse;

@Component
public class ReviewMapper implements RowMapper<ReviewResponse> {

    @Override
    public ReviewResponse mapRow(
            ResultSet rs,
            int rowNum) throws SQLException {

        ReviewResponse response = new ReviewResponse();

        // REVIEW DETAILS

        response.setReviewId(
                rs.getString("review_id")
        );

        response.setEventId(
                rs.getString("event_id")
        );

        response.setCategory(
                rs.getString("category")
        );

        response.setCategoryName(
                rs.getString("category_name")
        );

        // USER DETAILS

        response.setUserId(
                rs.getString("user_id")
        );

        response.setUserName(
                rs.getString("user_name")
        );

        // RATING DETAILS

        response.setRating(
                rs.getObject("rating", Double.class)
        );

        // REVIEW COMMENT

        String reviewComment =
                rs.getString("review_comment");

        response.setReview(reviewComment);

        response.setReviewComment(reviewComment);

        // REVIEW STATUS

        response.setStatus(
                rs.getString("status")
        );

        // ADMIN REPLY

        response.setReplyComment(
                rs.getString("reply_comment")
        );

        // AUDIT DETAILS

        response.setCreatedAt(
                rs.getObject(
                        "created_at",
                        LocalDateTime.class
                )
        );

        return response;
    }
}