package app.dto;

import lombok.Data;

@Data
public class CouponResponse {

    private String name;
    private String description;
    private String couponCode;
    private String image;
    private String discountDisplay;
    private String categoryId;
}