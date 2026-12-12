package app.entity;

import java.time.LocalDateTime;

import app.util.DocumentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "document_reviews")
@Data
@NoArgsConstructor
public class DocumentReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_review_id")
    private Long documentReviewId;

    @Column(name = "document_id", nullable = false, length = 100, unique = true)
    private String documentId;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    @Column(name = "document_record_id", nullable = false)
    private Long documentRecordId;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private DocumentStatus verificationStatus;

    @Column(name = "readable_and_complete")
    private Boolean readableAndComplete;

    @Column(name = "business_details_match")
    private Boolean businessDetailsMatch;

    @Column(name = "within_validity_period")
    private Boolean withinValidityPeriod;

    @Column(name = "reviewer_notes", length = 2000)
    private String reviewerNotes;

    @Column(name = "rejection_reason", length = 2000)
    private String rejectionReason;

    @Column(name = "reviewed_by", nullable = false, length = 100)
    private String reviewedBy;

    @Column(name = "reviewer_name", nullable = false, length = 255)
    private String reviewerName;

    @Column(name = "reviewed_at", nullable = false)
    private LocalDateTime reviewedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
