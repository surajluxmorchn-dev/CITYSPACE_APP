package app.util;

public enum DocumentCategory {
    LEGAL,
    BUSINESS,
    IDENTITY;

    public static DocumentCategory fromDocumentType(String documentType) {
        return switch (documentType) {
            case "AADHAAR_FRONT", "AADHAAR_BACK", "PAN" -> IDENTITY;
            case "GST_CERTIFICATE" -> BUSINESS;
            case "BANK_PROOF" -> LEGAL;
            default -> throw new IllegalArgumentException(
                    "Unsupported document type: " + documentType);
        };
    }
}
