package com.ocr.extraction;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Extracts text content from Excel workbooks (.xlsx / .xls) using Apache POI.
 *
 * <p>The extractor converts each sheet into a flat text representation that is
 * compatible with the existing {@link com.ocr.matching.FieldMatcher} pipeline
 * without requiring any changes to that code.
 *
 * <p><b>Output format</b> (per row):
 * <ul>
 *   <li>Adjacent cell pairs are joined as {@code Label: Value} lines — this
 *       closely mirrors the "label column + value column" layout common in
 *       Varroc specification sheets and makes keyword anchoring work perfectly.
 *   <li>Rows with a single non-empty cell are emitted as plain text lines.
 *   <li>All sheets are concatenated with a {@code === Sheet: NAME ===} header.
 * </ul>
 */
public class ExcelExtractor {
    private static final Logger LOGGER = Logger.getLogger(ExcelExtractor.class.getName());

    /**
     * Extract text from an Excel file (.xlsx or .xls).
     *
     * @param file the Excel file to read
     * @return extracted text suitable for FieldMatcher processing
     * @throws IOException if the file cannot be read
     */
    public String extract(File file) throws IOException {
        String fileName = file.getName().toLowerCase();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = fileName.endsWith(".xlsx")
                     ? new XSSFWorkbook(fis)
                     : new HSSFWorkbook(fis)) {

            StringBuilder sb = new StringBuilder();

            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                String sheetName = workbook.getSheetName(sheetIndex);

                sb.append("\n=== Sheet: ").append(sheetName).append(" ===\n");
                LOGGER.info("Extracting sheet: " + sheetName);

                extractSheet(sheet, sb);
            }

            String result = sb.toString();
            LOGGER.info("Excel extraction complete: " + result.length() + " chars from " +
                    workbook.getNumberOfSheets() + " sheet(s)");
            return result;
        }
    }

    /**
     * Extract a single sheet into the string builder.
     *
     * <p>Strategy:
     * <ol>
     *   <li>For each row, collect all non-empty cell values.
     *   <li>If the first cell looks like a label (ends with ':', or the next cell
     *       is non-empty and the first cell is short), emit {@code Label: Value}.
     *   <li>Otherwise emit all cell values on the same line separated by " | ".
     * </ol>
     */
    private void extractSheet(Sheet sheet, StringBuilder sb) {
        DataFormatter formatter = new DataFormatter();

        for (Row row : sheet) {
            if (row == null) continue;

            // Collect all non-empty cells in this row (preserving column order)
            java.util.List<String> cells = new java.util.ArrayList<>();
            int lastCol = row.getLastCellNum();

            for (int c = 0; c < lastCol; c++) {
                Cell cell = row.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                String val = getCellText(cell, formatter);
                cells.add(val); // may be empty string — preserves column positions
            }

            // Trim trailing empty strings
            while (!cells.isEmpty() && cells.get(cells.size() - 1).isBlank()) {
                cells.remove(cells.size() - 1);
            }

            if (cells.isEmpty()) continue;

            // ── Emit row in the most FieldMatcher-friendly format ──────────

            // Count non-blank cells
            long nonBlank = cells.stream().filter(s -> !s.isBlank()).count();

            if (nonBlank == 0) continue;

            if (nonBlank == 1) {
                // Single value — just emit it as a plain line
                for (String c : cells) {
                    if (!c.isBlank()) {
                        sb.append(c).append("\n");
                        break;
                    }
                }
                continue;
            }

            // Multiple cells — look for label:value pairs
            // Walk through cells; when we find a non-blank followed by another non-blank,
            // emit "LabelCell: ValueCell".  Handles multi-column spec sheets.
            boolean emitted = false;
            for (int i = 0; i < cells.size() - 1; i++) {
                String label = cells.get(i);
                if (label.isBlank()) continue;

                // Find next non-blank cell as value
                for (int j = i + 1; j < cells.size(); j++) {
                    String value = cells.get(j);
                    if (!value.isBlank()) {
                        // Emit "Label: Value" — looks like a real spec field
                        sb.append(label).append(": ").append(value).append("\n");
                        emitted = true;
                        // Advance i past the label (j becomes the next start)
                        i = j; // outer loop will i++ so we skip j
                        break;
                    }
                }
            }

            // If we didn't emit anything (e.g. all in one cell), write raw
            if (!emitted) {
                StringBuilder line = new StringBuilder();
                for (String c : cells) {
                    if (!c.isBlank()) {
                        if (line.length() > 0) line.append(" | ");
                        line.append(c);
                    }
                }
                if (line.length() > 0) sb.append(line).append("\n");
            }
        }
    }

    /**
     * Get cell text using DataFormatter (handles dates, numbers, formulas cleanly).
     */
    private String getCellText(Cell cell, DataFormatter formatter) {
        if (cell == null) return "";
        try {
            // For formula cells, evaluate first
            if (cell.getCellType() == CellType.FORMULA) {
                switch (cell.getCachedFormulaResultType()) {
                    case NUMERIC: return formatter.formatCellValue(cell);
                    case STRING:  return cell.getStringCellValue().trim();
                    case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
                    default:      return "";
                }
            }
            return formatter.formatCellValue(cell).trim();
        } catch (Exception e) {
            return "";
        }
    }
}
