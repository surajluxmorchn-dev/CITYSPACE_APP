package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RejectDocumentRequestDto extends DocumentReviewRequestDto {

    @NotBlank
    @Size(max = 2000)
    private String rejectionReason;
}
