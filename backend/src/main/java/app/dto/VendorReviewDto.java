package app.dto;

import java.time.LocalDateTime;

import app.util.VendorCategory;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorReviewDto {

    private Long reviewId;

    @NotBlank
    private String vendorId;

    @NotNull
    private VendorCategory category;

    @NotNull
    @Positive
    private Long customerId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer ratings;

    @Size(max = 1000)
    private String reviewComment;

    private LocalDateTime reviewDate;
}