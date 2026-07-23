package com.ocr.export;

import com.ocr.models.ExtractedField;
import com.ocr.models.ExtractionResult;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;

/**
 * Priority 2e — Per-PDF debug log exporter.
 *
 * <p>Writes a human-readable debug report for each extraction run.
 * The report captures:
 * <ul>
 *   <li>Document metadata (name, extraction method, time)</li>
 *   <li>For each field: value found, confidence, strategy that matched</li>
 *   <li>Fields NOT found (so gaps are easy to spot)</li>
 *   <li>The raw extracted text (truncated to first 4 KB)</li>
 * </ul>
 * Reports are written to {@code <outputDir>/ocr_debug_<filename>_<timestamp>.txt}.
 * </p>
 */
public class DebugExporter {
    private static final Logger LOGGER = Logger.getLogger(DebugExporter.class.getName());

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TS =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    /** Maximum raw-text chars to include in the debug report. */
    private static final int MAX_RAW_TEXT_CHARS = 4096;

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Exports a debug report to the given directory.
     *
     * @param result    the extraction result to dump
     * @param outputDir directory where the report file is written
     *                  (created if it doesn't exist)
     * @return the absolute path of the written file, or null on error
     */
    public static String export(ExtractionResult result, String outputDir) {
        if (result == null) return null;

        File dir = new File(outputDir);
        if (!dir.exists() && !dir.mkdirs()) {
            LOGGER.warning("DebugExporter: cannot create output dir: " + outputDir);
            return null;
        }

        String safeName = safeFilename(result.getDocumentName());
        String timestamp = (result.getExtractionTime() != null)
                ? result.getExtractionTime().format(FILE_TS)
                : "unknown";
        String filename = "ocr_debug_" + safeName + "_" + timestamp + ".txt";
        File outFile = new File(dir, filename);

        try (PrintWriter pw = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(
                        new FileOutputStream(outFile), StandardCharsets.UTF_8)))) {
            writeReport(pw, result);
            LOGGER.info("DebugExporter: wrote report → " + outFile.getAbsolutePath());
            return outFile.getAbsolutePath();
        } catch (IOException e) {
            LOGGER.warning("DebugExporter: failed to write report: " + e.getMessage());
            return null;
        }
    }

    /**
     * Returns the debug report as a String (for display in the UI or logging).
     *
     * @param result the extraction result to dump
     * @return formatted debug report
     */
    public static String toText(ExtractionResult result) {
        StringWriter sw = new StringWriter();
        writeReport(new PrintWriter(sw), result);
        return sw.toString();
    }

    // ── Report generation ──────────────────────────────────────────────────────

    private static void writeReport(PrintWriter pw, ExtractionResult result) {
        pw.println("══════════════════════════════════════════════════════════════");
        pw.println("  PCB OCR Extraction Debug Report");
        pw.println("══════════════════════════════════════════════════════════════");
        pw.println();

        // Metadata
        pw.println("Document : " + result.getDocumentName());
        pw.println("Extracted: " + (result.getExtractionTime() != null
                ? result.getExtractionTime().format(DT_FMT) : "unknown"));
        pw.println("Method   : " + nvl(result.getExtractionMethod(), "unknown"));
        pw.println();

        // Field results table
        List<ExtractedField> fields = result.getFields();
        pw.println("──────────────────────────────────────────────────────────────");
        pw.printf("%-35s %-25s %6s%n", "FIELD", "VALUE", "CONF");
        pw.println("──────────────────────────────────────────────────────────────");

        int found = 0, notFound = 0;
        List<String> missingFields = new ArrayList<>();

        for (ExtractedField f : fields) {
            String val = f.getValue();
            boolean isFound = val != null && !val.isBlank()
                    && !val.equalsIgnoreCase("not found")
                    && !val.equalsIgnoreCase("na");
            if (isFound) {
                found++;
                String display = val;
                if (f.hasTolerance()) display += "  [tol: " + f.getTolerance() + "]";
                pw.printf("%-35s %-25s %5.0f%%%n",
                        truncate(f.getFieldName(), 34),
                        truncate(display, 24),
                        f.getConfidence() * 100);
            } else {
                notFound++;
                missingFields.add(f.getFieldName());
                pw.printf("%-35s %-25s  ----%n",
                        truncate(f.getFieldName(), 34),
                        "(not found)");
            }
        }

        pw.println("──────────────────────────────────────────────────────────────");
        pw.printf("TOTAL: %d found, %d not found (out of %d)%n",
                found, notFound, fields.size());
        pw.println();

        // Missing fields summary
        if (!missingFields.isEmpty()) {
            pw.println("NOT FOUND:");
            missingFields.forEach(name -> pw.println("  • " + name));
            pw.println();
        }

        // Extra metadata (strategy hints, format detection etc.)
        Map<String, String> meta = result.getMetadata();
        if (meta != null && !meta.isEmpty()) {
            pw.println("METADATA:");
            meta.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> pw.printf("  %-25s = %s%n", e.getKey(), e.getValue()));
            pw.println();
        }

        // Raw text excerpt
        String rawText = result.getRawText();
        if (rawText != null && !rawText.isBlank()) {
            pw.println("──────────────────────────────────────────────────────────────");
            pw.println("RAW TEXT (first " + MAX_RAW_TEXT_CHARS + " chars):");
            pw.println("──────────────────────────────────────────────────────────────");
            String excerpt = rawText.length() > MAX_RAW_TEXT_CHARS
                    ? rawText.substring(0, MAX_RAW_TEXT_CHARS) + "\n... [TRUNCATED]"
                    : rawText;
            pw.println(excerpt);
        }

        pw.println();
        pw.println("══════════════════════════════════════════════════════════════");
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private static String safeFilename(String name) {
        if (name == null || name.isBlank()) return "unknown";
        return name.replaceAll("[^a-zA-Z0-9._-]", "_")
                   .replaceAll("_+", "_")
                   .replaceAll("_(pdf|PDF)$", "")
                   .replaceAll("^_|_$", "");
    }

    private static String nvl(String s, String def) {
        return (s != null && !s.isBlank()) ? s : def;
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
