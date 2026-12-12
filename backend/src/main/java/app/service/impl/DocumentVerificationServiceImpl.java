package app.service.impl;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.DocumentVerificationDao;
import app.dao.VendorDao;
import app.dto.DocumentRecordProjection;
import app.dto.DocumentReviewRequestDto;
import app.dto.DocumentSummaryDto;
import app.dto.RejectDocumentRequestDto;
import app.dto.DocumentUploadRequestDto;
import app.dto.VerifyDocumentRequestDto;
import app.dto.VendorDocumentDto;
import app.dto.DocumentVendorInfoDto;
import app.exception.GlobalException.DocumentNotFoundException;
import app.exception.GlobalException.InvalidDocumentFilterException;
import app.exception.GlobalException.ReviewConflictException;
import app.exception.GlobalException.VendorNotFoundException;
import app.mapper.ApplicationMapper;
import app.service.DocumentVerificationService;
import app.service.VendorIdParser;
import app.util.DocumentCategory;
import app.util.DocumentStatus;

@Service
public class DocumentVerificationServiceImpl
        implements DocumentVerificationService {

    private static final Set<String> DOCUMENT_TYPES = Set.of(
            "AADHAAR_FRONT",
            "AADHAAR_BACK",
            "PAN",
            "GST_CERTIFICATE",
            "BANK_PROOF");

    private final DocumentVerificationDao documentDao;
    private final VendorDao vendorDao;
    private final ApplicationMapper mapper;

    public DocumentVerificationServiceImpl(
            DocumentVerificationDao documentDao,
            VendorDao vendorDao,
            ApplicationMapper mapper) {
        this.documentDao = documentDao;
        this.vendorDao = vendorDao;
        this.mapper = mapper;
    }

    @Override
    public List<VendorDocumentDto> getVendorDocuments(
            String vendorId,
            String categoryFilter,
            String statusFilter) {
        String id = VendorIdParser.parse(vendorId);
        DocumentVendorInfoDto vendor = requireVendor(id, vendorId);
        DocumentCategory category = parseCategory(categoryFilter);
        DocumentStatus status = parseStatus(statusFilter);

        return documentDao.findDocumentsByVendor(id, category, status).stream()
                .map(record -> mapper.toVendorDocumentDto(record, vendor))
                .toList();
    }

    @Override
    public List<VendorDocumentDto> getAllDocuments(
            String categoryFilter,
            String statusFilter) {
        DocumentCategory category = parseCategory(categoryFilter);
        DocumentStatus status = parseStatus(statusFilter);
        List<DocumentRecordProjection> records =
                documentDao.findAllDocuments(category, status);
        Map<String, DocumentVendorInfoDto> vendors = mapper.toVendorDtos(
                        vendorDao.findAllVendorRecords()).stream()
                .collect(Collectors.toMap(
                        DocumentVendorInfoDto::getVendorId,
                        Function.identity(),
                        (first, ignored) -> first));
        return records.stream()
                .map(record -> mapper.toVendorDocumentDto(
                        record, vendors.get(record.getVendorId())))
                .toList();
    }

    @Override
    public DocumentSummaryDto getDocumentSummary(String vendorId) {
        String id = VendorIdParser.parse(vendorId);
        requireVendor(id, vendorId);

        List<DocumentRecordProjection> documents =
                documentDao.findDocumentsByVendor(id, null, null);
        long verified = countStatus(documents, DocumentStatus.VERIFIED);
        long pending = countStatus(documents, DocumentStatus.PENDING);
        long rejected = countStatus(documents, DocumentStatus.REJECTED);
        return new DocumentSummaryDto(
                id,
                documents.size(),
                verified,
                pending,
                rejected);
    }

    @Override
    public DocumentSummaryDto getDocumentSummary() {
        List<DocumentRecordProjection> documents =
                documentDao.findAllDocuments(null, null);
        return new DocumentSummaryDto(
                null,
                documents.size(),
                countStatus(documents, DocumentStatus.VERIFIED),
                countStatus(documents, DocumentStatus.PENDING),
                countStatus(documents, DocumentStatus.REJECTED));
    }

    @Override
    public VendorDocumentDto getDocument(String documentId) {
        ParsedDocumentId parsedId = parseDocumentId(documentId);
        DocumentRecordProjection record =
                documentDao.findDocument(parsedId.documentType(), parsedId.recordId());
        if (record == null) {
            throw new DocumentNotFoundException(
                    "Document not found: " + documentId);
        }
        DocumentVendorInfoDto vendor = requireVendor(
                record.getVendorId(),
                record.getVendorId());
        return mapper.toVendorDocumentDto(record, vendor);
    }

    @Override
    @Transactional
    public VendorDocumentDto uploadDocument(
            String vendorId,
            String documentId,
            DocumentUploadRequestDto request) {
        String parsedVendorId = VendorIdParser.parse(vendorId);
        DocumentVendorInfoDto vendor = requireVendor(parsedVendorId, vendorId);
        ParsedDocumentId parsedId = parseDocumentId(documentId);

        if (request.getDocumentCategory()
                != categoryForDocumentType(parsedId.documentType())) {
            throw new InvalidDocumentFilterException(
                    "Document category does not match document type");
        }

        DocumentRecordProjection existing = documentDao.findDocumentForUpload(
                parsedId.documentType(),
                parsedId.recordId(),
                parsedVendorId);
        if (existing == null) {
            throw new DocumentNotFoundException(
                    "Document upload target not found for vendor: " + documentId);
        }

        DocumentStatus currentStatus = existing.getVerificationStatus();
        if (currentStatus == null) {
            currentStatus = DocumentStatus.PENDING;
        }
        if (currentStatus == DocumentStatus.VERIFIED) {
            throw new ReviewConflictException(
                    "Verified documents cannot be replaced");
        }
        if (currentStatus != DocumentStatus.PENDING
                && currentStatus != DocumentStatus.REJECTED) {
            throw new ReviewConflictException(
                    "Document cannot be uploaded in its current status");
        }

        int updated = documentDao.updateDocumentUpload(
                parsedId.documentType(),
                parsedId.recordId(),
                parsedVendorId,
                currentStatus,
                request.getDocumentPath().trim());
        if (updated != 1) {
            throw new ReviewConflictException(
                    "Document status changed before the upload completed");
        }

        DocumentRecordProjection uploaded = documentDao.findDocument(
                parsedId.documentType(), parsedId.recordId());
        if (uploaded == null) {
            throw new DocumentNotFoundException(
                    "Uploaded document could not be retrieved: " + documentId);
        }
        return mapper.toVendorDocumentDto(uploaded, vendor);
    }

    @Override
    @Transactional
    public VendorDocumentDto verifyDocument(
            String documentId,
            VerifyDocumentRequestDto request) {
        return reviewDocument(
                documentId, request, DocumentStatus.VERIFIED, null);
    }

    @Override
    @Transactional
    public VendorDocumentDto rejectDocument(
            String documentId,
            RejectDocumentRequestDto request) {
        return reviewDocument(
                documentId,
                request,
                DocumentStatus.REJECTED,
                request.getRejectionReason().trim());
    }

    private VendorDocumentDto reviewDocument(
            String documentId,
            DocumentReviewRequestDto request,
            DocumentStatus status,
            String rejectionReason) {
        ParsedDocumentId parsedId = parseDocumentId(documentId);
        DocumentRecordProjection record =
                documentDao.findDocument(parsedId.documentType(), parsedId.recordId());
        if (record == null) {
            throw new DocumentNotFoundException(
                    "Document not found: " + documentId);
        }
        requireVendor(
                record.getVendorId(),
                record.getVendorId());
        DocumentStatus currentStatus = record.getVerificationStatus();
        boolean canReview = currentStatus == DocumentStatus.PENDING
                || (status == DocumentStatus.VERIFIED
                        && currentStatus == DocumentStatus.REJECTED);
        if (!canReview) {
            throw new ReviewConflictException(
                    status == DocumentStatus.VERIFIED
                            ? "Only PENDING or REJECTED documents can be verified"
                            : "Only PENDING documents can be rejected");
        }

        String legacyRemarks = status == DocumentStatus.REJECTED
                ? rejectionReason : null;
        int updated = documentDao.updateDocumentStatus(
                parsedId.documentType(),
                parsedId.recordId(),
                status.name(),
                legacyRemarks);
        if (updated != 1) {
            throw new ReviewConflictException(
                    "The document was already reviewed");
        }

        if (status == DocumentStatus.REJECTED) {
            documentDao.upsertReview(
                    documentId.trim(),
                    parsedId.documentType(),
                    parsedId.recordId(),
                    record.getVendorId(),
                    status.name(),
                    request.getReadableAndComplete(),
                    request.getBusinessDetailsMatch(),
                    request.getWithinValidityPeriod(),
                    request.getReviewerNotes(),
                    rejectionReason,
                    request.getReviewerId().trim(),
                    request.getReviewerName().trim());
        } else {
            documentDao.updateReviewStatus(
                    documentId.trim(),
                    parsedId.documentType(),
                    parsedId.recordId(),
                    record.getVendorId(),
                    status.name());
        }
        return getDocument(documentId);
    }

    private ParsedDocumentId parseDocumentId(String documentId) {
        String[] parts = documentId == null ? new String[0]
                : documentId.trim().split(":", -1);
        if (parts.length != 2 || parts[0].isBlank()) {
            throw new InvalidDocumentFilterException(
                    "Document ID must use TYPE:recordId format");
        }

        String type = parts[0].trim().toUpperCase(Locale.ROOT);
        if (!DOCUMENT_TYPES.contains(type)) {
            throw new InvalidDocumentFilterException(
                    "Unsupported document type in document ID");
        }
        try {
            long recordId = Long.parseLong(parts[1]);
            if (recordId <= 0) {
                throw new NumberFormatException();
            }
            return new ParsedDocumentId(type, recordId);
        } catch (NumberFormatException ex) {
            throw new InvalidDocumentFilterException(
                    "Document record ID must be a positive number");
        }
    }

    private DocumentVendorInfoDto requireVendor(String id, String requestedId) {
        if (id == null || id.isBlank()) {
            throw new VendorNotFoundException(
                    "Vendor not found: " + requestedId);
        }
        List<DocumentVendorInfoDto> vendors = mapper.toVendorDtos(
                vendorDao.findVendorRecordsById(id));
        if (vendors.isEmpty()) {
            throw new VendorNotFoundException(
                    "Vendor not found: " + requestedId);
        }
        return vendors.get(0);
    }

    private DocumentCategory parseCategory(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return DocumentCategory.valueOf(
                    value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidDocumentFilterException(
                    "Category must be LEGAL, BUSINESS, or IDENTITY");
        }
    }

    private DocumentCategory categoryForDocumentType(String documentType) {
        try {
            return DocumentCategory.fromDocumentType(documentType);
        } catch (IllegalArgumentException exception) {
            throw new InvalidDocumentFilterException(
                    "Unsupported document type in document ID");
        }
    }

    private DocumentStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return DocumentStatus.valueOf(
                    value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidDocumentFilterException(
                    "Status must be VERIFIED, PENDING, or REJECTED");
        }
    }

    private long countStatus(
            List<DocumentRecordProjection> documents,
            DocumentStatus status) {
        return documents.stream()
                .filter(document -> document.getVerificationStatus() == status)
                .count();
    }

    private record ParsedDocumentId(String documentType, Long recordId) {
    }
}
