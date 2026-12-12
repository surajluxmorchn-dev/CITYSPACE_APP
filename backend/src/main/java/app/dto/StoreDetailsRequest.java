
package app.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.Size;

public record StoreDetailsRequest(
        String storeName,
        @Size(max = 500, message = "Business type cannot exceed 500 characters")
        String businessType,
        String storeDescription,
        String storeCategory,
        String mainCategory,
        List<String> subcategories,
        String orderProcessingTime,
        String returnPolicy,
        String cancellationPolicy,
        String giftWrapping,
        String streetAddress,
        String addressType,
        String city,
        String area,
        String state,
        String postalCode,
        BigDecimal latitude,
        BigDecimal longitude,
        Map<String, Object> workingDaysHours,
        String storeLogo
) {}
