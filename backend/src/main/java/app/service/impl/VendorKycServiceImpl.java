package app.service.impl;


import java.util.Locale;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import app.dto.VendorKycRequest;
import app.repository.VendorKycRepository;
import app.service.VendorKycEncryptionService;
import app.service.VendorKycFileStorageService;
import app.util.KycValidationUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorKycServiceImpl {

    private final VendorKycRepository vendorKycRepository;

    private final VendorKycEncryptionService encryptionService;

    private final VendorKycFileStorageService fileStorageService;

    // ==================================================
    // SUBMIT KYC DETAILS
    // ==================================================

    @Transactional
    public String submitKyc(VendorKycRequest request) {

        // 1. VALIDATE REQUEST

        validateRequest(request);

        // 2. NORMALIZE AADHAAR AND PAN NUMBER

        String aadhaarNumber =
                request.getAadhaarNumber().trim();

        String panNumber =
                request.getPanNumber()
                        .trim()
                        .toUpperCase(Locale.ROOT);

        // 3. VALIDATE PAN DETAILS

        if (!KycValidationUtil.isValidPan(
                panNumber,
                request.getPanName().trim())) {

            throw new IllegalArgumentException(
                    "Invalid PAN number or PAN name"
            );
        }

        // 4. ENCRYPT SENSITIVE INFORMATION

        String encryptedAadhaar =
                encryptionService.encrypt(
                        aadhaarNumber
                );

        String encryptedPan =
                encryptionService.encrypt(
                        panNumber
                );

        // 5. UPLOAD AADHAAR FRONT

        String aadhaarFrontPath =
                fileStorageService.storeFile(
                        request.getAadhaarFront(),
                        "aadhaar-front"
                );

        // 6. UPLOAD AADHAAR BACK

        String aadhaarBackPath =
                fileStorageService.storeFile(
                        request.getAadhaarBack(),
                        "aadhaar-back"
                );

        // 7. UPLOAD PAN DOCUMENT

        String panDocumentPath =
                fileStorageService.storeFile(
                        request.getPanDocument(),
                        "pan-document"
                );

        // 8. RESOLVE AUTHENTICATED VENDOR ID AND SAVE KYC DETAILS

        String vendorId = resolveVendorId();

        int result = vendorKycRepository.saveKyc(

                vendorId,

                encryptedAadhaar,

                request.getAadhaarName().trim(),

                request.getDateOfBirth(),

                aadhaarFrontPath,

                aadhaarBackPath,

                encryptedPan,

                request.getPanName().trim(),

                panDocumentPath
        );

        // 9. VALIDATE DATABASE INSERTION

        if (result != 1) {

            throw new IllegalStateException(
                    "Unable to submit KYC details"
            );
        }

        return "KYC details submitted successfully";
    }

    // ==================================================
    // VALIDATE KYC REQUEST
    // ==================================================

    private void validateRequest(
            VendorKycRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "KYC request is required"
            );
        }

        // AADHAAR NUMBER VALIDATION

        validateRequired(
                request.getAadhaarNumber(),
                "Aadhaar number"
        );

        if (!request.getAadhaarNumber()
                .trim()
                .matches("^[2-9][0-9]{11}$")) {

            throw new IllegalArgumentException(
                    "Invalid Aadhaar number format"
            );
        }

        // AADHAAR NAME VALIDATION

        validateRequired(
                request.getAadhaarName(),
                "Aadhaar name"
        );

        // DATE OF BIRTH VALIDATION

        if (request.getDateOfBirth() == null) {

            throw new IllegalArgumentException(
                    "Date of birth is required"
            );
        }

        // PAN NUMBER VALIDATION

        validateRequired(
                request.getPanNumber(),
                "PAN number"
        );

        // PAN NAME VALIDATION

        validateRequired(
                request.getPanName(),
                "PAN name"
        );

        // DOCUMENT VALIDATION

        validateDocument(
                request.getAadhaarFront(),
                "Aadhaar front image"
        );

        validateDocument(
                request.getAadhaarBack(),
                "Aadhaar back image"
        );

        validateDocument(
                request.getPanDocument(),
                "PAN document"
        );
    }

    // ==================================================
    // VALIDATE REQUIRED FIELD
    // ==================================================

    private void validateRequired(
            String value,
            String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }
    }

    // ==================================================
    // VALIDATE DOCUMENT
    // ==================================================

    private void validateDocument(
            MultipartFile file,
            String documentName) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    documentName + " is required"
            );
        }

        if (file.getSize() > 5L * 1024 * 1024) {

            throw new IllegalArgumentException(
                    documentName
                    + " must not exceed 5 MB"
            );
        }
    }

    private String resolveVendorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().isBlank()
                && !"anonymousUser".equals(authentication.getName())) {
            return authentication.getName();
        }
        throw new IllegalStateException("Authenticated vendor identity is required for KYC submission");
    }
}