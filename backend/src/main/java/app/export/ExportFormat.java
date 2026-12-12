package app.export;

import java.util.Locale;

public enum ExportFormat {

    CSV("text/csv;charset=UTF-8"),

    XLSX("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),

    PDF("application/pdf");

    public final String mime;

    ExportFormat(String mime) {

        this.mime = mime;
    }

    // ==========================================
    // PARSE AND VALIDATE EXPORT FORMAT
    // ==========================================

    public static ExportFormat parse(String format) {

        if (format == null || format.isBlank()) {

            throw new IllegalArgumentException(
                    "Export format is required"
            );
        }

        try {

            return ExportFormat.valueOf(
                    format.trim()
                            .toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Format must be CSV, XLSX or PDF"
            );
        }
    }
}