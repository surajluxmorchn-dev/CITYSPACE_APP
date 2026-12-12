package app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import app.util.CloudinaryImageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorGstFileStorageService {

    private final CloudinaryImageUtil cloudinaryImageUtil;

    private static final String GST_FOLDER =
            "cityspace/vendor-registration/gst";

    // UPLOAD GST CERTIFICATE

    public String storeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "GST certificate is required"
            );
        }

        List<String> uploadedFiles =
                cloudinaryImageUtil.storeFiles(
                        GST_FOLDER,
                        new MultipartFile[]{file}
                );

        if (uploadedFiles == null
                || uploadedFiles.isEmpty()
                || uploadedFiles.get(0) == null
                || uploadedFiles.get(0).isBlank()) {

            throw new IllegalStateException(
                    "Unable to upload GST certificate"
            );
        }

        return uploadedFiles.get(0);
    }

    // GENERATE SIGNED URL

    public String getDocumentUrl(String storedUrl) {

        return cloudinaryImageUtil.toSignedUrl(
                storedUrl
        );
    }
}