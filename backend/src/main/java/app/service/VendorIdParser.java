package app.service;

import java.util.Locale;

import app.exception.GlobalException.InvalidDocumentFilterException;

public final class VendorIdParser {

    private VendorIdParser() {
    }

    public static String parse(String vendorId) {
        if (vendorId == null || vendorId.isBlank()) {
            throw new InvalidDocumentFilterException("Vendor ID is required");
        }

        String normalized = vendorId.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("(?:[A-Z]{3}-?[0-9]+|[0-9]+)")) {
            throw new InvalidDocumentFilterException(
                    "Vendor ID must contain a supported vendor prefix and numeric ID");
        }
        return normalized;
    }
}
