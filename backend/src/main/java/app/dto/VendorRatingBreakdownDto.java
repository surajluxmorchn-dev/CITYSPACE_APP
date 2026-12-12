package app.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorRatingBreakdownDto {

    private Integer stars;

    private Long reviewCount;

    private BigDecimal percentage;
}