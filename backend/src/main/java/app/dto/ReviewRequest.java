package app.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ReviewRequest {

    @NotBlank(message = "Target ID is required")
    @JsonProperty("id")
    @JsonAlias({
        "Id",
        "storeId",
        "eventId",
        "venueId",
        "targetId"
    })
    private String id;

    @JsonProperty("userId")
    @JsonAlias("user_id")
    private String userId;

    @JsonProperty("userName")
    @JsonAlias({
        "user_name",
        "name"
    })
    private String userName;

    @JsonProperty("categoryName")
    @JsonAlias({
        "category_name",
        "category"
    })
    private String categoryName;

    @NotNull(message = "Please give some rating")
    @DecimalMin(
        value = "1.0",
        message = "Rating must be at least 1"
    )
    @DecimalMax(
        value = "5.0",
        message = "Rating must not exceed 5"
    )
    private Double rating;

    @JsonProperty("reviewComment")
    @JsonAlias({
        "review_comment",
        "comment",
        "review"
    })
    private String reviewComment;
}