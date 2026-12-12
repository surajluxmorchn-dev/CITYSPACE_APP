package app.controller.AdminControllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.DocumentApiResponseDto;
import app.dto.DocumentUploadRequestDto;
import app.dto.VendorDocumentDto;
import app.service.DocumentVerificationService;

@RestController
@RequestMapping("/api/vendors/{vendorId}/documents")
public class DocumentUploadController {

    private final DocumentVerificationService documentService;

    public DocumentUploadController(DocumentVerificationService documentService) {
        this.documentService = documentService;
    }

    @PutMapping("/{documentId}")
    public ResponseEntity<DocumentApiResponseDto<VendorDocumentDto>> uploadDocument(
            @PathVariable String vendorId,
            @PathVariable String documentId,
            @Valid @RequestBody DocumentUploadRequestDto request) {
        return ResponseEntity.ok(DocumentApiResponseDto.of(
                documentService.uploadDocument(vendorId, documentId, request)));
    }
}
