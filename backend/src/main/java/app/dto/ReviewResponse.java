package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ReviewResponse {

    private String reviewId;

    private String eventId;

    private String category;

    private String categoryName;

    private String userId;

    private String userName;

    private Double rating;

    private String review;

    private String reviewComment;

    private String status;

    private String replyComment;

    private LocalDateTime createdAt;
}