package app.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class VendorKycFileStorageService {

    private final CloudinaryImageUtil cloudinaryImageUtil;

    private static final String KYC_FOLDER =
            "cityspace/vendor-registration/kyc";

    private static final Set<String> DOCUMENT_TYPES =
            Set.of(
                    "aadhaar-front",
                    "aadhaar-back",
                    "pan-document"
            );

    // ==================================================
    // UPLOAD KYC DOCUMENT
    // ==================================================

    public String storeFile(
            MultipartFile file,
            String documentType) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "KYC document is required"
            );
        }

        if (documentType == null
                || !DOCUMENT_TYPES.contains(documentType)) {

            throw new IllegalArgumentException(
                    "Invalid KYC document type"
            );
        }

        String folderName =
                KYC_FOLDER + "/" + documentType;

        List<String> uploadedFiles =
                cloudinaryImageUtil.storeFiles(
                        folderName,
                        new MultipartFile[]{file}
                );

        if (uploadedFiles == null
                || uploadedFiles.isEmpty()
                || uploadedFiles.get(0) == null
                || uploadedFiles.get(0).isBlank()) {

            throw new IllegalStateException(
                    "Unable to upload " + documentType
            );
        }

        return uploadedFiles.get(0);
    }

    // ==================================================
    // GENERATE SIGNED URL
    // ==================================================

    public String getDocumentUrl(String storedUrl) {

        if (storedUrl == null || storedUrl.isBlank()) {

            throw new IllegalArgumentException(
                    "KYC document URL is required"
            );
        }

        return cloudinaryImageUtil.toSignedUrl(
                storedUrl
        );
    }
}