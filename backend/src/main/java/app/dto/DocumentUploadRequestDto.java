package app.dto;

import app.util.DocumentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentUploadRequestDto {

    @NotNull
    private DocumentCategory documentCategory;

    @NotBlank
    @Size(max = 500)
    private String documentPath;
}
