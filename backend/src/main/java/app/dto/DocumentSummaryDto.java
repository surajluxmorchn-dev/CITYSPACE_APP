package app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentSummaryDto {

    private String vendorId;
    private long totalUploaded;
    private long verified;
    private long pending;
    private long rejected;
}
