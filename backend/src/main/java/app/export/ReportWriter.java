package app.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import org.springframework.stereotype.Component;

@Component
public class ReportWriter {

    private static final String FONT_PATH =
            "/reports/DejaVuSans.ttf";

    private static final int COLUMN_WIDTH = 24 * 256;

    private static final float PDF_FONT_SIZE = 10;

    private static final float PDF_LINE_HEIGHT = 14;

    private static final float PDF_MARGIN = 36;

    // ==================================================
    // GENERATE REPORT
    // ==================================================

    public byte[] write(
            ExportFormat format,
            Map<String, List<Map<String, Object>>> sections) {

        Objects.requireNonNull(
                format,
                "Export format is required"
        );

        Objects.requireNonNull(
                sections,
                "Report sections are required"
        );

        if (sections.isEmpty()) {

            throw new IllegalArgumentException(
                    "Report sections cannot be empty"
            );
        }

        try {

            return switch (format) {

                case CSV -> csv(sections);

                case XLSX -> excel(sections);

                case PDF -> pdf(sections);
            };

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Could not write report in "
                            + format.name()
                            + " format",
                    e
            );
        }
    }

    // ==================================================
    // CONVERT VALUE TO STRING
    // ==================================================

    private String display(Object value) {

        if (value == null) {

            return "";
        }

        if (value instanceof BigDecimal decimal) {

            return decimal.toPlainString();
        }

        return value.toString();
    }

    // ==================================================
    // CSV FIELD ESCAPING
    // ==================================================

    private String csvField(Object value) {

        String text = display(value);

        // Prevent spreadsheet formula injection

        if (value instanceof String
                && (
                    text.startsWith("\t")
                    || text.startsWith("\r")
                    || text.startsWith("\n")
                    || text.stripLeading()
                            .matches("(?s)^[=+@-].*")
                )) {

            text = "'" + text;
        }

        // Escape double quotes

        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    // ==================================================
    // GENERATE CSV REPORT
    // ==================================================

    private byte[] csv(
            Map<String, List<Map<String, Object>>> sections) {

        StringBuilder output = new StringBuilder();

        output.append("section,row,field,value\r\n");

        for (Map.Entry<String, List<Map<String, Object>>> section
                : sections.entrySet()) {

            String sectionName = section.getKey();

            List<Map<String, Object>> rows =
                    section.getValue();

            if (rows == null || rows.isEmpty()) {

                output.append(csvField(sectionName))
                        .append(",0,,\r\n");

                continue;
            }

            int rowNumber = 0;

            for (Map<String, Object> row : rows) {

                rowNumber++;

                for (Map.Entry<String, Object> entry
                        : row.entrySet()) {

                    output.append(csvField(sectionName))
                            .append(',')
                            .append(rowNumber)
                            .append(',')
                            .append(csvField(entry.getKey()))
                            .append(',')
                            .append(csvField(entry.getValue()))
                            .append("\r\n");
                }
            }
        }

        return output.toString()
                .getBytes(StandardCharsets.UTF_8);
    }

    // ==================================================
    // GENERATE EXCEL REPORT
    // ==================================================

    private byte[] excel(
            Map<String, List<Map<String, Object>>> sections)
            throws IOException {

        try (
                XSSFWorkbook workbook = new XSSFWorkbook();

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream()
        ) {

            CellStyle headerStyle =
                    createHeaderStyle(workbook);

            for (Map.Entry<String, List<Map<String, Object>>> section
                    : sections.entrySet()) {

                String sheetName = uniqueSheetName(
                        workbook,
                        section.getKey()
                );

                Sheet sheet =
                        workbook.createSheet(sheetName);

                List<Map<String, Object>> data =
                        section.getValue();

                // Handle empty report data

                if (data == null || data.isEmpty()) {

                    sheet.createRow(0)
                            .createCell(0)
                            .setCellValue("No matching rows");

                    sheet.setColumnWidth(0, COLUMN_WIDTH);

                    continue;
                }

                // Collect all column names

                Set<String> columnNames =
                        new LinkedHashSet<>();

                for (Map<String, Object> row : data) {

                    columnNames.addAll(row.keySet());
                }

                List<String> keys =
                        new ArrayList<>(columnNames);

                // Create header row

                Row header = sheet.createRow(0);

                for (int i = 0; i < keys.size(); i++) {

                    Cell cell = header.createCell(i);

                    cell.setCellValue(keys.get(i));

                    cell.setCellStyle(headerStyle);
                }

                // Create report data rows

                int rowIndex = 1;

                for (Map<String, Object> values : data) {

                    Row row = sheet.createRow(rowIndex++);

                    for (int i = 0; i < keys.size(); i++) {

                        Object value =
                                values.get(keys.get(i));

                        Cell cell = row.createCell(i);

                        setCellValue(cell, value);
                    }
                }

                // Freeze header row

                sheet.createFreezePane(0, 1);

                // Set column width

                for (int i = 0; i < keys.size(); i++) {

                    sheet.setColumnWidth(
                            i,
                            COLUMN_WIDTH
                    );
                }
            }

            workbook.write(output);

            return output.toByteArray();
        }
    }

    // ==================================================
    // EXCEL HEADER STYLE
    // ==================================================

    private CellStyle createHeaderStyle(
            XSSFWorkbook workbook) {

        Font font = workbook.createFont();

        font.setBold(true);

        CellStyle style =
                workbook.createCellStyle();

        style.setFont(font);

        return style;
    }

    // ==================================================
    // EXCEL CELL VALUE
    // ==================================================

    private void setCellValue(Cell cell, Object value) {

        if (value == null) {

            cell.setBlank();

            return;
        }

        if (value instanceof Boolean booleanValue) {

            cell.setCellValue(booleanValue);

            return;
        }

        if (value instanceof Number number) {

            try {

                BigDecimal decimal =
                        new BigDecimal(number.toString());

                double numericValue =
                        number.doubleValue();

                if (decimal.precision() <= 15
                        && Double.isFinite(numericValue)) {

                    cell.setCellValue(numericValue);

                } else {

                    // Preserve large numeric values as text

                    cell.setCellValue(
                            decimal.toPlainString()
                    );
                }

            } catch (NumberFormatException exception) {

                cell.setCellValue(display(value));
            }

            return;
        }

        String text = display(value);

        // Excel supports a maximum of 32767 characters
        // in a single cell

        if (text.length() > 32767) {

            text = text.substring(0, 32767);
        }

        cell.setCellValue(text);
    }

    // ==================================================
    // GENERATE UNIQUE EXCEL SHEET NAME
    // ==================================================

    private String uniqueSheetName(
            XSSFWorkbook workbook,
            String requestedName) {

        String baseName =
                WorkbookUtil.createSafeSheetName(
                        requestedName
                );

        if (baseName == null || baseName.isBlank()) {

            baseName = "Report";
        }

        String sheetName = baseName;

        int count = 1;

        while (workbook.getSheet(sheetName) != null) {

            String suffix = "_" + count++;

            int maximumLength =
                    31 - suffix.length();

            String prefix = baseName.substring(
                    0,
                    Math.min(
                            baseName.length(),
                            maximumLength
                    )
            );

            sheetName = prefix + suffix;
        }

        return sheetName;
    }

    // ==================================================
    // GENERATE PDF REPORT
    // ==================================================

    private byte[] pdf(
            Map<String, List<Map<String, Object>>> sections)
            throws IOException {

        try (
                PDDocument document = new PDDocument();

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream();

                InputStream input =
                        ReportWriter.class
                                .getResourceAsStream(FONT_PATH)
        ) {

            if (input == null) {

                throw new IOException(
                        "PDF font resource not found: "
                                + FONT_PATH
                );
            }

            PDType0Font font =
                    PDType0Font.load(document, input);

            try (PdfText text = new PdfText(document, font)) {

                // Report title

                text.line("CITYSPACE ADMIN REPORT");

                text.line("");

                for (Map.Entry<String, List<Map<String, Object>>> section
                        : sections.entrySet()) {

                    text.line(
                            "================================"
                    );

                    text.line(section.getKey());

                    text.line(
                            "================================"
                    );

                    List<Map<String, Object>> rows =
                            section.getValue();

                    if (rows == null || rows.isEmpty()) {

                        text.line("No matching rows");

                        text.line("");

                        continue;
                    }

                    int count = 0;

                    for (Map<String, Object> row : rows) {

                        text.line("Row " + (++count));

                        for (Map.Entry<String, Object> entry
                                : row.entrySet()) {

                            text.line(
                                    entry.getKey()
                                    + " = "
                                    + display(entry.getValue())
                            );
                        }

                        text.line("");
                    }
                }
            }

            document.save(output);

            return output.toByteArray();
        }
    }

    // ==================================================
    // PDF TEXT AND PAGINATION
    // ==================================================

    private static class PdfText implements AutoCloseable {

        private final PDDocument document;

        private final PDType0Font font;

        private PDPageContentStream stream;

        private int lines;

        private static final float PAGE_WIDTH =
                PDRectangle.A4.getWidth();

        private static final float PAGE_HEIGHT =
                PDRectangle.A4.getHeight();

        private static final float MAX_TEXT_WIDTH =
                PAGE_WIDTH - (PDF_MARGIN * 2);

        private static final int MAX_LINES =
                (int) (
                    (PAGE_HEIGHT
                            - PDF_MARGIN * 2
                            - PDF_FONT_SIZE)
                    / PDF_LINE_HEIGHT
                ) + 1;

        PdfText(
                PDDocument document,
                PDType0Font font) {

            this.document = document;

            this.font = font;
        }

        // ==============================================
        // WRITE TEXT WITH AUTOMATIC LINE WRAPPING
        // ==============================================

        void line(String text) throws IOException {

            if (text == null) {

                text = "";
            }

            StringBuilder buffer =
                    new StringBuilder();

            float width = 0;

            for (int codePoint
                    : text.codePoints().toArray()) {

                String character =
                        Character.isISOControl(codePoint)
                                ? " "
                                : Character.toString(
                                        codePoint
                                );

                float characterWidth;

                try {

                    characterWidth =
                            font.getStringWidth(character)
                            / 1000
                            * PDF_FONT_SIZE;

                } catch (IllegalArgumentException exception) {

                    // Replace unsupported font characters

                    character = "?";

                    characterWidth =
                            font.getStringWidth(character)
                            / 1000
                            * PDF_FONT_SIZE;
                }

                if (width + characterWidth > MAX_TEXT_WIDTH
                        && !buffer.isEmpty()) {

                    emit(buffer.toString());

                    buffer.setLength(0);

                    width = 0;
                }

                buffer.append(character);

                width += characterWidth;
            }

            emit(buffer.toString());
        }

        // ==============================================
        // WRITE LINE TO PDF PAGE
        // ==============================================

        private void emit(String line)
                throws IOException {

            if (stream == null || lines >= MAX_LINES) {

                createPage();
            }

            stream.showText(line);

            stream.newLine();

            lines++;
        }

        // ==============================================
        // CREATE NEW PDF PAGE
        // ==============================================

        private void createPage() throws IOException {

            close();

            PDPage page = new PDPage(PDRectangle.A4);

            document.addPage(page);

            stream = new PDPageContentStream(
                    document,
                    page
            );

            stream.beginText();

            stream.setFont(
                    font,
                    PDF_FONT_SIZE
            );

            stream.setLeading(
                    PDF_LINE_HEIGHT
            );

            stream.newLineAtOffset(
                    PDF_MARGIN,
                    PAGE_HEIGHT - PDF_MARGIN - PDF_FONT_SIZE
            );

            lines = 0;
        }

        // ==============================================
        // CLOSE PDF STREAM
        // ==============================================

        @Override
        public void close() throws IOException {

            if (stream != null) {

                PDPageContentStream currentStream =
                        stream;

                stream = null;

                try {

                    currentStream.endText();

                } finally {

                    currentStream.close();
                }
            }
        }
    }
}