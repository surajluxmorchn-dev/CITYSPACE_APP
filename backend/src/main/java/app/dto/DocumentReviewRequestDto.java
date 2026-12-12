package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public abstract class DocumentReviewRequestDto {

    @NotBlank
    @Size(max = 100)
    private String reviewerId;

    @NotBlank
    @Size(max = 255)
    private String reviewerName;

    @NotNull
    private Boolean readableAndComplete;

    @NotNull
    private Boolean businessDetailsMatch;

    @NotNull
    private Boolean withinValidityPeriod;

    @Size(max = 2000)
    private String reviewerNotes;
}
