package app.dao;

import java.util.List;

import app.dto.DocumentRecordProjection;
import app.util.DocumentCategory;
import app.util.DocumentStatus;

public interface DocumentVerificationDao {

    List<DocumentRecordProjection> findDocumentsByVendor(
            String vendorId,
            DocumentCategory category,
            DocumentStatus status);

    List<DocumentRecordProjection> findAllDocuments(
            DocumentCategory category,
            DocumentStatus status);

    DocumentRecordProjection findDocument(
            String documentType,
            Long recordId);

    DocumentRecordProjection findDocumentForUpload(
            String documentType,
            Long recordId,
            String vendorId);

    int updateDocumentUpload(
            String documentType,
            Long recordId,
            String vendorId,
            DocumentStatus currentStatus,
            String documentPath);

    int updateDocumentStatus(
            String documentType,
            Long recordId,
            String status,
            String remarks);

    int updateReviewStatus(
            String documentId,
            String documentType,
            Long recordId,
            String vendorId,
            String status);

    void upsertReview(
            String documentId,
            String documentType,
            Long recordId,
            String vendorId,
            String status,
            Boolean readableAndComplete,
            Boolean businessDetailsMatch,
            Boolean withinValidityPeriod,
            String reviewerNotes,
            String rejectionReason,
            String reviewerId,
            String reviewerName);
}