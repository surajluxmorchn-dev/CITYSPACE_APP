package app.dto;

import lombok.Data;

@Data
public class CouponCheckResponse {

    private String couponCode;
    private boolean available;
    private String message;
}