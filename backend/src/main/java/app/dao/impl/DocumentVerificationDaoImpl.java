package app.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.DocumentVerificationDao;
import app.dto.DocumentRecordProjection;
import app.mapper.ApplicationMapper;
import app.util.DocumentCategory;
import app.util.DocumentStatus;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class DocumentVerificationDaoImpl implements DocumentVerificationDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${document.list.aadhaar.front}")
    private String aadhaarFrontListQuery;

    @Value("${document.list.aadhaar.back}")
    private String aadhaarBackListQuery;

    @Value("${document.list.pan}")
    private String panListQuery;

    @Value("${document.list.gst}")
    private String gstListQuery;

    @Value("${document.list.bank}")
    private String bankListQuery;

    @Value("${document.detail.aadhaar.front}")
    private String aadhaarFrontDetailQuery;

    @Value("${document.detail.aadhaar.back}")
    private String aadhaarBackDetailQuery;

    @Value("${document.detail.pan}")
    private String panDetailQuery;

    @Value("${document.detail.gst}")
    private String gstDetailQuery;

    @Value("${document.detail.bank}")
    private String bankDetailQuery;

    @Value("${document.upload.lookup.aadhaar.front}")
    private String aadhaarFrontUploadLookupQuery;

    @Value("${document.upload.lookup.aadhaar.back}")
    private String aadhaarBackUploadLookupQuery;

    @Value("${document.upload.lookup.pan}")
    private String panUploadLookupQuery;

    @Value("${document.upload.lookup.gst}")
    private String gstUploadLookupQuery;

    @Value("${document.upload.lookup.bank}")
    private String bankUploadLookupQuery;

    @Value("${document.review.upsert}")
    private String documentReviewUpsertQuery;

    @Value("${document.status.update.aadhaar.front}")
    private String aadhaarFrontStatusUpdateQuery;

    @Value("${document.status.update.aadhaar.back}")
    private String aadhaarBackStatusUpdateQuery;

    @Value("${document.status.update.pan}")
    private String panStatusUpdateQuery;

    @Value("${document.status.update.gst}")
    private String gstStatusUpdateQuery;

    @Value("${document.status.update.bank}")
    private String bankStatusUpdateQuery;

    @Override
    public List<DocumentRecordProjection> findDocumentsByVendor(
            String vendorId,
            DocumentCategory category,
            DocumentStatus status) {
        List<DocumentRecordProjection> documents = new ArrayList<>();

        if (matchesCategory(category, "AADHAAR_FRONT")) {
            addDocuments(documents, aadhaarFrontListQuery, vendorId, status);
        }
        if (matchesCategory(category, "AADHAAR_BACK")) {
            addDocuments(documents, aadhaarBackListQuery, vendorId, status);
        }
        if (matchesCategory(category, "PAN")) {
            addDocuments(documents, panListQuery, vendorId, status);
        }
        if (matchesCategory(category, "GST_CERTIFICATE")) {
            addDocuments(documents, gstListQuery, vendorId, status);
        }
        if (matchesCategory(category, "BANK_PROOF")) {
            addDocuments(documents, bankListQuery, vendorId, status);
        }
        return documents;
    }

    @Override
    public List<DocumentRecordProjection> findAllDocuments(
            DocumentCategory category,
            DocumentStatus status) {
        List<DocumentRecordProjection> documents = new ArrayList<>();
        if (matchesCategory(category, "AADHAAR_FRONT")) {
            addDocuments(documents, aadhaarFrontListQuery, null, status);
        }
        if (matchesCategory(category, "AADHAAR_BACK")) {
            addDocuments(documents, aadhaarBackListQuery, null, status);
        }
        if (matchesCategory(category, "PAN")) {
            addDocuments(documents, panListQuery, null, status);
        }
        if (matchesCategory(category, "GST_CERTIFICATE")) {
            addDocuments(documents, gstListQuery, null, status);
        }
        if (matchesCategory(category, "BANK_PROOF")) {
            addDocuments(documents, bankListQuery, null, status);
        }
        return documents;
    }

    private boolean matchesCategory(
            DocumentCategory category,
            String documentType) {
        return category == null
                || category == DocumentCategory.fromDocumentType(documentType);
    }

    @Override
    public DocumentRecordProjection findDocument(
            String documentType,
            Long recordId) {
        String sql;
        switch (documentType) {
            case "AADHAAR_FRONT":
                sql = aadhaarFrontDetailQuery;
                break;
            case "AADHAAR_BACK":
                sql = aadhaarBackDetailQuery;
                break;
            case "PAN":
                sql = panDetailQuery;
                break;
            case "GST_CERTIFICATE":
                sql = gstDetailQuery;
                break;
            case "BANK_PROOF":
                sql = bankDetailQuery;
                break;
            default:
                return null;
        }

        List<DocumentRecordProjection> result = jdbcTemplate.query(
                sql,
                ApplicationMapper.DOCUMENT_RECORD,
                recordId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public DocumentRecordProjection findDocumentForUpload(
            String documentType,
            Long recordId,
            String vendorId) {
        String sql;
        switch (documentType) {
            case "AADHAAR_FRONT":
                sql = aadhaarFrontUploadLookupQuery;
                break;
            case "AADHAAR_BACK":
                sql = aadhaarBackUploadLookupQuery;
                break;
            case "PAN":
                sql = panUploadLookupQuery;
                break;
            case "GST_CERTIFICATE":
                sql = gstUploadLookupQuery;
                break;
            case "BANK_PROOF":
                sql = bankUploadLookupQuery;
                break;
            default:
                return null;
        }

        List<DocumentRecordProjection> result = jdbcTemplate.query(
                sql,
                ApplicationMapper.DOCUMENT_RECORD,
                recordId,
                vendorId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    @Transactional
    public int updateDocumentUpload(
            String documentType,
            Long recordId,
            String vendorId,
            DocumentStatus currentStatus,
            String documentPath) {
        String sql;
        switch (documentType) {
            case "AADHAAR_FRONT":
                sql = "UPDATE vendor_kyc_details k "
                        + "LEFT JOIN document_reviews r ON r.document_type = 'AADHAAR_FRONT' "
                        + "AND r.document_record_id = k.kyc_id "
                        + "SET k.aadhaar_front_path = ?, "
                        + "k.aadhaar_front_status = 'PENDING', "
                        + "k.aadhaar_front_remarks = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE k.aadhaar_front_remarks END, "
                        + "k.updated_at = CURRENT_TIMESTAMP "
                        + "WHERE k.kyc_id = ? AND k.vendor_id = ? "
                        + "AND COALESCE(r.verification_status, k.aadhaar_front_status, "
                        + "'PENDING') = ?";
                break;
            case "AADHAAR_BACK":
                sql = "UPDATE vendor_kyc_details k "
                        + "LEFT JOIN document_reviews r ON r.document_type = 'AADHAAR_BACK' "
                        + "AND r.document_record_id = k.kyc_id "
                        + "SET k.aadhaar_back_path = ?, "
                        + "k.aadhaar_back_status = 'PENDING', "
                        + "k.aadhaar_back_remarks = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE k.aadhaar_back_remarks END, "
                        + "k.updated_at = CURRENT_TIMESTAMP "
                        + "WHERE k.kyc_id = ? AND k.vendor_id = ? "
                        + "AND COALESCE(r.verification_status, k.aadhaar_back_status, "
                        + "'PENDING') = ?";
                break;
            case "PAN":
                sql = "UPDATE vendor_kyc_details k "
                        + "LEFT JOIN document_reviews r ON r.document_type = 'PAN' "
                        + "AND r.document_record_id = k.kyc_id "
                        + "SET k.pan_document_path = ?, "
                        + "k.pan_document_status = 'PENDING', "
                        + "k.pan_document_remarks = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE k.pan_document_remarks END, "
                        + "k.updated_at = CURRENT_TIMESTAMP "
                        + "WHERE k.kyc_id = ? AND k.vendor_id = ? "
                        + "AND COALESCE(r.verification_status, k.pan_document_status, "
                        + "'PENDING') = ?";
                break;
            case "GST_CERTIFICATE":
                sql = "UPDATE gst_details g "
                        + "LEFT JOIN document_reviews r "
                        + "ON r.document_type = 'GST_CERTIFICATE' "
                        + "AND r.document_record_id = g.gst_id "
                        + "SET g.gst_certificate_path = ?, "
                        + "g.gst_document_status = 'PENDING', "
                        + "g.gst_document_remarks = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE g.gst_document_remarks END, "
                        + "g.updated_at = CURRENT_TIMESTAMP "
                        + "WHERE g.gst_id = ? AND g.vendor_id = ? "
                        + "AND COALESCE(r.verification_status, g.gst_document_status, "
                        + "'PENDING') = ?";
                break;
            case "BANK_PROOF":
                sql = "UPDATE bank_details b "
                        + "LEFT JOIN document_reviews r ON r.document_type = 'BANK_PROOF' "
                        + "AND r.document_record_id = b.bank_id "
                        + "SET b.bank_document_path = ?, "
                        + "b.bank_document_status = 'PENDING', "
                        + "b.bank_document_remarks = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE b.bank_document_remarks END, "
                        + "b.updated_at = CURRENT_TIMESTAMP "
                        + "WHERE b.bank_id = ? AND b.vendor_id = ? "
                        + "AND COALESCE(r.verification_status, b.bank_document_status, "
                        + "'PENDING') = ?";
                break;
            default:
                return 0;
        }

        int updated = jdbcTemplate.update(
                sql,
                documentPath,
                currentStatus.name(),
                recordId,
                vendorId,
                currentStatus.name());
        if (updated != 1) {
            return updated;
        }

        jdbcTemplate.update(
                "UPDATE document_reviews SET verification_status = 'PENDING', "
                        + "rejection_reason = CASE WHEN ? = 'REJECTED' "
                        + "THEN NULL ELSE rejection_reason END, "
                        + "updated_at = CURRENT_TIMESTAMP "
                        + "WHERE document_id = ? AND document_type = ? "
                        + "AND document_record_id = ? AND vendor_id = ? "
                        + "AND verification_status = ?",
                currentStatus.name(),
                documentType + ":" + recordId,
                documentType,
                recordId,
                vendorId,
                currentStatus.name());
        return updated;
    }

    @Override
    @Transactional
    public int updateDocumentStatus(
            String documentType,
            Long recordId,
            String status,
            String remarks) {
        String sql;
        switch (documentType) {
            case "AADHAAR_FRONT":
                sql = aadhaarFrontStatusUpdateQuery;
                break;
            case "AADHAAR_BACK":
                sql = aadhaarBackStatusUpdateQuery;
                break;
            case "PAN":
                sql = panStatusUpdateQuery;
                break;
            case "GST_CERTIFICATE":
                sql = gstStatusUpdateQuery;
                break;
            case "BANK_PROOF":
                sql = bankStatusUpdateQuery;
                break;
            default:
                return 0;
        }
        return jdbcTemplate.update(sql, status, remarks, recordId, status);
    }

    @Override
    @Transactional
    public int updateReviewStatus(
            String documentId,
            String documentType,
            Long recordId,
            String vendorId,
            String status) {
        return jdbcTemplate.update(
                "UPDATE document_reviews SET verification_status = ?, "
                        + "updated_at = CURRENT_TIMESTAMP "
                        + "WHERE document_id = ? AND document_type = ? "
                        + "AND document_record_id = ? AND vendor_id = ?",
                status,
                documentId,
                documentType,
                recordId,
                vendorId);
    }

    @Override
    @Transactional
    public void upsertReview(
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
            String reviewerName) {
        jdbcTemplate.update(
                documentReviewUpsertQuery,
                documentId,
                documentType,
                recordId,
                vendorId,
                status,
                readableAndComplete,
                businessDetailsMatch,
                withinValidityPeriod,
                reviewerNotes,
                rejectionReason,
                reviewerId,
                reviewerName);
    }

    private void addDocuments(
            List<DocumentRecordProjection> documents,
            String sql,
            String vendorId,
            DocumentStatus status) {
        String statusValue = status == null ? null : status.name();
        documents.addAll(jdbcTemplate.query(
                sql,
                ApplicationMapper.DOCUMENT_RECORD,
                vendorId,
                vendorId,
                statusValue,
                statusValue));
    }
}
