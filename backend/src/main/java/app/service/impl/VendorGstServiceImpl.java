package app.service.impl;


import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dto.VendorGstRequest;
import app.repository.VendorGstRepository;
import app.service.VendorGstFileStorageService;
import app.service.VendorGstService;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class VendorGstServiceImpl implements VendorGstService {

    private final VendorGstRepository vendorGstRepository;

    private final VendorGstFileStorageService fileStorageService;

    // SUBMIT GST DETAILS

    @Override
    @Transactional
    public String submitGst(VendorGstRequest request) {

        // VALIDATE REQUEST

        if (request == null) {

            throw new IllegalArgumentException(
                    "GST request is required"
            );
        }

        validateRequired(
                request.getGstNumber(),
                "GST number"
        );

        validateRequired(
                request.getLegalName(),
                "Legal name"
        );

        validateRequired(
                request.getBusinessType(),
                "Business type"
        );

        validateRequired(
                request.getRegistrationNumber(),
                "Registration number"
        );

        validateRequired(
                request.getBusinessAddress(),
                "Business address"
        );

        // VALIDATE GST CERTIFICATE

        if (request.getGstCertificate() == null
                || request.getGstCertificate().isEmpty()) {

            throw new IllegalArgumentException(
                    "GST certificate is required"
            );
        }

        // UPLOAD GST CERTIFICATE TO CLOUDINARY

        String gstCertificatePath =
                fileStorageService.storeFile(
                        request.getGstCertificate()
                );

        // SAVE GST DETAILS IN DATABASE

        int result = vendorGstRepository.saveGst(

                request.getGstNumber()
                        .trim()
                        .toUpperCase(Locale.ROOT),

                request.getLegalName().trim(),

                request.getBusinessType().trim(),

                request.getRegistrationNumber().trim(),

                request.getBusinessAddress().trim(),

                gstCertificatePath
        );

        if (result != 1) {

            throw new IllegalStateException(
                    "Unable to submit GST details"
            );
        }

        return "GST details submitted successfully";
    }

    // COMMON VALIDATION

    private void validateRequired(
            String value,
            String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }
    }
}