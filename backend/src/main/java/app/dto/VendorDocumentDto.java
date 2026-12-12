
package app.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorDocumentDto {

    private String documentId;
    private String vendorId;

    private String vendorName;

    private Long recordId;

    private String documentType;

    private String documentCategory;

    private String documentName;

    private String documentPath;

    private String verificationStatus;

    private String remarks;

    private Boolean readableAndComplete;

    private Boolean businessDetailsMatch;

    private Boolean withinValidityPeriod;

    private String reviewerNotes;

    private String rejectionReason;

    private String reviewerId;

    private String reviewerName;

    private LocalDateTime reviewedAt;
}
