package app.service.impl;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import app.dto.VendorBankRequest;
import app.repository.VendorBankRepository;
import app.service.VendorBankFileStorageService;
import app.service.VendorBankService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorBankServiceImpl
        implements VendorBankService {

    private final VendorBankRepository vendorBankRepository;

    private final VendorBankFileStorageService fileStorageService;

    // ==================================================
    // SUBMIT BANK DETAILS
    // ==================================================

    @Override
    @Transactional
    public String submitBankDetails(
            VendorBankRequest request) {

        // 1. VALIDATE REQUEST

        validateRequest(request);

        // 2. NORMALIZE BANK DETAILS

        String accountNumber =
                request.getAccountNumber().trim();

        String accountHolderName =
                request.getAccountHolderName().trim();

        String bankName =
                request.getBankName().trim();

        String ifscCode =
                request.getIfscCode()
                        .trim()
                        .toUpperCase(Locale.ROOT);

        String branchAddress =
                request.getBranchAddress().trim();

        // 3. UPLOAD BANK DOCUMENT TO CLOUDINARY

        String bankDocumentPath =
                fileStorageService.storeBankDocument(
                        request.getBankDocument()
                );

        // 4. SAVE BANK DETAILS IN DATABASE

        int rowsInserted =
                vendorBankRepository.saveBankDetails(
                        accountNumber,
                        accountHolderName,
                        bankName,
                        ifscCode,
                        branchAddress,
                        bankDocumentPath
                );

        // 5. VALIDATE DATABASE INSERTION

        if (rowsInserted != 1) {

            throw new IllegalStateException(
                    "Failed to save bank details"
            );
        }

        return "Bank details submitted successfully";
    }

    // ==================================================
    // VALIDATE BANK REQUEST
    // ==================================================

    private void validateRequest(
            VendorBankRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Bank details request is required"
            );
        }

        // ACCOUNT NUMBER VALIDATION

        validateRequired(
                request.getAccountNumber(),
                "Account number"
        );

        if (!request.getAccountNumber()
                .trim()
                .matches("^[0-9]+$")) {

            throw new IllegalArgumentException(
                    "Account number must contain only digits"
            );
        }

        // ACCOUNT HOLDER NAME VALIDATION

        validateRequired(
                request.getAccountHolderName(),
                "Account holder name"
        );

        // BANK NAME VALIDATION

        validateRequired(
                request.getBankName(),
                "Bank name"
        );

        // IFSC CODE VALIDATION

        validateRequired(
                request.getIfscCode(),
                "IFSC code"
        );

        String ifscCode =
                request.getIfscCode()
                        .trim()
                        .toUpperCase(Locale.ROOT);

        if (!ifscCode.matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {

            throw new IllegalArgumentException(
                    "Invalid IFSC code format"
            );
        }

        // BRANCH ADDRESS VALIDATION

        validateRequired(
                request.getBranchAddress(),
                "Branch address"
        );

        // BANK DOCUMENT VALIDATION

        validateDocument(
                request.getBankDocument()
        );
    }

    // ==================================================
    // COMMON REQUIRED FIELD VALIDATION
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
    // VALIDATE BANK DOCUMENT
    // ==================================================

    private void validateDocument(
            MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Bank document is required"
            );
        }

        if (file.getSize() > 5L * 1024 * 1024) {

            throw new IllegalArgumentException(
                    "Bank document must not exceed 5 MB"
            );
        }
    }
}