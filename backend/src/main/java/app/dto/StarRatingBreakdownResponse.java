package app.dto;

import lombok.Data;

@Data
public class StarRatingBreakdownResponse {

    private Integer starRating;

    private Long reviewCount;

    private Double percentage;
}