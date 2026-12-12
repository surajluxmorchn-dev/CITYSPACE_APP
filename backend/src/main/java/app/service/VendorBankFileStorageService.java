package app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorBankFileStorageService {

    private final CloudinaryImageUtil cloudinaryImageUtil;

    private static final String BANK_FOLDER =
            "cityspace/vendor-registration/bank";

    // ==================================================
    // UPLOAD BANK DOCUMENT
    // ==================================================

    public String storeBankDocument(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Bank document is required"
            );
        }

        List<String> uploadedFiles =
                cloudinaryImageUtil.storeFiles(
                        BANK_FOLDER,
                        new MultipartFile[]{file}
                );

        if (uploadedFiles == null
                || uploadedFiles.isEmpty()
                || uploadedFiles.get(0) == null
                || uploadedFiles.get(0).isBlank()) {

            throw new IllegalStateException(
                    "Unable to upload bank document"
            );
        }

        return uploadedFiles.get(0);
    }

    // ==================================================
    // GENERATE SIGNED DOCUMENT URL
    // ==================================================

    public String getDocumentUrl(String storedUrl) {

        if (storedUrl == null || storedUrl.isBlank()) {

            throw new IllegalArgumentException(
                    "Bank document URL is required"
            );
        }

        return cloudinaryImageUtil.toSignedUrl(
                storedUrl
        );
    }
}