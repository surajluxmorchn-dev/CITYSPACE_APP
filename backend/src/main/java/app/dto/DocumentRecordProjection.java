package app.dto;

import app.util.DocumentStatus;

public class DocumentRecordProjection {

    private final String vendorId;
    private final Long recordId;
    private final String documentType;
    private final String category;
    private final String documentName;
    private final String documentPath;
    private final DocumentStatus verificationStatus;
    private final String remarks;
    private final Boolean readableAndComplete;
    private final Boolean businessDetailsMatch;
    private final Boolean withinValidityPeriod;
    private final String reviewerNotes;
    private final String rejectionReason;
    private final String reviewerId;
    private final String reviewerName;
    private final java.time.LocalDateTime reviewedAt;

    public DocumentRecordProjection(
            String vendorId,
            Long recordId,
            String documentType,
            String category,
            String documentName,
            String documentPath,
            DocumentStatus verificationStatus,
            String remarks,
            Boolean readableAndComplete,
            Boolean businessDetailsMatch,
            Boolean withinValidityPeriod,
            String reviewerNotes,
            String rejectionReason,
            String reviewerId,
            String reviewerName,
            java.time.LocalDateTime reviewedAt) {
        this.vendorId = vendorId;
        this.recordId = recordId;
        this.documentType = documentType;
        this.category = category;
        this.documentName = documentName;
        this.documentPath = documentPath;
        this.verificationStatus = verificationStatus;
        this.remarks = remarks;
        this.readableAndComplete = readableAndComplete;
        this.businessDetailsMatch = businessDetailsMatch;
        this.withinValidityPeriod = withinValidityPeriod;
        this.reviewerNotes = reviewerNotes;
        this.rejectionReason = rejectionReason;
        this.reviewerId = reviewerId;
        this.reviewerName = reviewerName;
        this.reviewedAt = reviewedAt;
    }

    public String getVendorId() {
        return vendorId;
    }

    public Long getRecordId() {
        return recordId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public String getCategory() {
        return category;
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getDocumentPath() {
        return documentPath;
    }

    public DocumentStatus getVerificationStatus() {
        return verificationStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public Boolean getReadableAndComplete() {
        return readableAndComplete;
    }

    public Boolean getBusinessDetailsMatch() {
        return businessDetailsMatch;
    }

    public Boolean getWithinValidityPeriod() {
        return withinValidityPeriod;
    }

    public String getReviewerNotes() {
        return reviewerNotes;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getReviewerId() {
        return reviewerId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public java.time.LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
}
