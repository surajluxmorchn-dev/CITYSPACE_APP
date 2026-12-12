package app.controller.AdminControllers;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.DocumentApiResponseDto;
import app.dto.DocumentSummaryDto;
import app.dto.RejectDocumentRequestDto;
import app.dto.VerifyDocumentRequestDto;
import app.dto.VendorDocumentDto;
import app.dto.DocumentVendorInfoDto;
import app.service.DocumentVerificationService;
import app.service.VendorService;

@RestController
@RequestMapping("/api/admin/document-verification")
public class DocumentVerificationController {

    private final DocumentVerificationService documentService;
    private final VendorService vendorService;

    public DocumentVerificationController(
            DocumentVerificationService documentService,
            VendorService vendorService) {
        this.documentService = documentService;
        this.vendorService = vendorService;
    }

    @GetMapping("/vendors")
    public ResponseEntity<DocumentApiResponseDto<List<DocumentVendorInfoDto>>> getVendors() {
        return ResponseEntity.ok(DocumentApiResponseDto.of(vendorService.getVendors()));
    }

    @GetMapping("/vendors/search")
    public ResponseEntity<DocumentApiResponseDto<List<DocumentVendorInfoDto>>> searchVendors(
            @RequestParam(required = false) String vendorName,
            @RequestParam(required = false) String vendorId) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                vendorService.searchVendors(vendorName, vendorId)));
    }

    @GetMapping("/vendors/{vendorId}")
    public ResponseEntity<DocumentApiResponseDto<DocumentVendorInfoDto>> getVendor(
            @PathVariable String vendorId) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                vendorService.getVendor(vendorId)));
    }

    @GetMapping("/vendors/{vendorId}/documents")
    public ResponseEntity<DocumentApiResponseDto<List<VendorDocumentDto>>> getVendorDocuments(
            @PathVariable String vendorId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.getVendorDocuments(vendorId, category, status)));
    }

    @GetMapping("/vendors/{vendorId}/documents/summary")
    public ResponseEntity<DocumentApiResponseDto<DocumentSummaryDto>> getDocumentSummary(
            @PathVariable String vendorId) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.getDocumentSummary(vendorId)));
    }

    @GetMapping("/documents")
    public ResponseEntity<DocumentApiResponseDto<List<VendorDocumentDto>>> getDocuments(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.getAllDocuments(category, status)));
    }

    @GetMapping("/documents/summary")
    public ResponseEntity<DocumentApiResponseDto<DocumentSummaryDto>> getDocumentSummary() {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.getDocumentSummary()));
    }

    @GetMapping("/documents/{documentId}")
    public ResponseEntity<DocumentApiResponseDto<VendorDocumentDto>> getDocument(
            @PathVariable String documentId) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.getDocument(documentId)));
    }

    @PostMapping("/documents/{documentId}/verify")
    public ResponseEntity<DocumentApiResponseDto<VendorDocumentDto>> verifyDocument(
            @PathVariable String documentId,
            @RequestBody(required = false) VerifyDocumentRequestDto request) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.verifyDocument(documentId, request)));
    }

    @PostMapping("/documents/{documentId}/reject")
    public ResponseEntity<DocumentApiResponseDto<VendorDocumentDto>> rejectDocument(
            @PathVariable String documentId,
            @Valid @RequestBody RejectDocumentRequestDto request) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.rejectDocument(documentId, request)));
    }
}