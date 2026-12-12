package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewUpdateRequest {

    @Pattern(
        regexp = "(?i)APPROVED|REJECTED",
        message = "Invalid status. Allowed values: APPROVED, REJECTED"
    )
    private String status;

    @Size(
        max = 255,
        message = "Reply comment cannot exceed 255 characters"
    )
    private String replyComment;
}