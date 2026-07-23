package com.ocr.extraction;

import java.util.logging.Logger;

/**
 * Detects the PCB specification format/series from a PDF filename and/or
 * first-page text content.
 *
 * <p>Different manufacturers and internal tools produce PCB spec sheets in
 * recognisably different layouts. Knowing the format in advance lets downstream
 * components apply format-specific extraction strategies (e.g. different anchor
 * keywords, different context window sizes, or skipping OCR entirely for
 * digitally-born PDFs).
 *
 * <h3>Detected formats</h3>
 * <ul>
 *   <li>{@link PdfFormat#FORMAT_30879}   — Ascent-Circuits / 30879-series drawing</li>
 *   <li>{@link PdfFormat#FORMAT_14SW}    — Automotive / 14SW-series spec</li>
 *   <li>{@link PdfFormat#FORMAT_PANEL}   — Panel / array drawing (UPDATED_PANEL_DRAWING-*)</li>
 *   <li>{@link PdfFormat#FORMAT_PWB}     — PWB spec sheet (M55000092_* / PWB_*)</li>
 *   <li>{@link PdfFormat#FORMAT_SHINDEGEN} — Shindegen Japanese format (プリント基板 / 基板仕様)</li>
 *   <li>{@link PdfFormat#FORMAT_GENERIC} — Unknown / multi-format fallback</li>
 * </ul>
 */
public class FormatDetector {
    private static final Logger LOGGER = Logger.getLogger(FormatDetector.class.getName());

    /** Enumeration of all known PCB specification formats. */
    public enum PdfFormat {
        /** Ascent-Circuits internal drawing series (30879-xxxxxx-Vxx-DD). */
        FORMAT_30879,
        /** Automotive spec series (14SW xxxxxx-*). */
        FORMAT_14SW,
        /** Panel / array drawing (UPDATED_PANEL_DRAWING-*, DEV-SK-*). */
        FORMAT_PANEL,
        /** PWB spec sheet (M55000092_* / PWB_*). */
        FORMAT_PWB,
        /** Shindegen Japanese PCB spec (基板仕様 / プリント基板). */
        FORMAT_SHINDEGEN,
        /** CU-OBD / OBD series drawing. */
        FORMAT_OBD,
        /** Unknown format — generic extraction applied. */
        FORMAT_GENERIC
    }

    /**
     * Detects the PDF format from the filename and optionally from the first
     * few hundred characters of page text.
     *
     * @param filename      the bare filename (e.g. {@code "30879-006A01-V04-DD.pdf"})
     * @param firstPageText first-page extracted text (may be empty)
     * @return the detected {@link PdfFormat}
     */
    public static PdfFormat detect(String filename, String firstPageText) {
        String name = (filename == null) ? "" : filename.toUpperCase();
        String text = (firstPageText == null) ? "" : firstPageText.toUpperCase();

        // ── Filename fingerprints ──────────────────────────────────────────────────
        if (name.matches(".*\\b30879[-_].*")) {
            LOGGER.info("FormatDetector: FORMAT_30879 (filename: " + filename + ")");
            return PdfFormat.FORMAT_30879;
        }
        if (name.matches(".*\\b14SW\\d.*")) {
            LOGGER.info("FormatDetector: FORMAT_14SW (filename: " + filename + ")");
            return PdfFormat.FORMAT_14SW;
        }
        if (name.contains("PANEL_DRAWING") || name.contains("PANEL-DRAWING")
                || name.matches(".*DEV[-_]SK[-_].*")) {
            LOGGER.info("FormatDetector: FORMAT_PANEL (filename: " + filename + ")");
            return PdfFormat.FORMAT_PANEL;
        }
        if (name.matches(".*\\bPWB[_\\-].*") || name.matches(".*M55000092.*")) {
            LOGGER.info("FormatDetector: FORMAT_PWB (filename: " + filename + ")");
            return PdfFormat.FORMAT_PWB;
        }
        if (name.contains("OBD")) {
            LOGGER.info("FormatDetector: FORMAT_OBD (filename: " + filename + ")");
            return PdfFormat.FORMAT_OBD;
        }

        // ── Text-content fingerprints (first-page text) ───────────────────────────
        // Japanese characters or Shindegen-specific headers
        if (text.contains("基板仕様") || text.contains("プリント基板")
                || text.contains("基板厚") || text.contains("ソルダーレジスト")
                || text.contains("HEAT PROOF PRE-FLUX") || text.contains("PREFLUX")) {
            LOGGER.info("FormatDetector: FORMAT_SHINDEGEN (text fingerprint)");
            return PdfFormat.FORMAT_SHINDEGEN;
        }
        if (text.contains("30879")) {
            LOGGER.info("FormatDetector: FORMAT_30879 (text fingerprint)");
            return PdfFormat.FORMAT_30879;
        }
        if (text.contains("14SW")) {
            LOGGER.info("FormatDetector: FORMAT_14SW (text fingerprint)");
            return PdfFormat.FORMAT_14SW;
        }
        if (text.contains("PANEL DRAWING") || text.contains("ARRAY DRAWING")) {
            LOGGER.info("FormatDetector: FORMAT_PANEL (text fingerprint)");
            return PdfFormat.FORMAT_PANEL;
        }
        if (text.contains("PWB SPECIFICATION") || text.contains("PWB SPEC")) {
            LOGGER.info("FormatDetector: FORMAT_PWB (text fingerprint)");
            return PdfFormat.FORMAT_PWB;
        }

        LOGGER.info("FormatDetector: FORMAT_GENERIC (no fingerprint matched for: " + filename + ")");
        return PdfFormat.FORMAT_GENERIC;
    }

    /**
     * Returns {@code true} if the format is expected to be a digitally-born vector PDF
     * (i.e. PDFBox can extract high-quality text without Tesseract OCR).
     *
     * @param format the detected format
     * @return {@code true} if the format is digital-native
     */
    public static boolean isDigitalPdf(PdfFormat format) {
        switch (format) {
            case FORMAT_30879:
            case FORMAT_14SW:
                return true;   // These series are always generated digitally in CAD tools
            default:
                return false;  // All others may be scanned — fall back to OCR
        }
    }

    /**
     * Returns whether the format uses a checkbox-table layout for fields like
     * Via Filling and Scoring (instead of a text label+value layout).
     *
     * @param format the detected format
     * @return {@code true} if the format has checkbox-table fields
     */
    public static boolean hasCheckboxTableFields(PdfFormat format) {
        switch (format) {
            case FORMAT_SHINDEGEN:
            case FORMAT_OBD:
            case FORMAT_GENERIC:
                return true;
            default:
                return false;
        }
    }
}
