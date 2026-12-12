package app.service;

import java.util.List;

import app.dto.DocumentSummaryDto;
import app.dto.DocumentUploadRequestDto;
import app.dto.RejectDocumentRequestDto;
import app.dto.VerifyDocumentRequestDto;
import app.dto.VendorDocumentDto;

public interface DocumentVerificationService {

    List<VendorDocumentDto> getVendorDocuments(
            String vendorId,
            String category,
            String status);

    List<VendorDocumentDto> getAllDocuments(String category, String status);

    DocumentSummaryDto getDocumentSummary(String vendorId);

    DocumentSummaryDto getDocumentSummary();

    VendorDocumentDto getDocument(String documentId);

    VendorDocumentDto uploadDocument(
            String vendorId,
            String documentId,
            DocumentUploadRequestDto request);

    VendorDocumentDto verifyDocument(
            String documentId,
            VerifyDocumentRequestDto request);

    VendorDocumentDto rejectDocument(
            String documentId,
            RejectDocumentRequestDto request);
}