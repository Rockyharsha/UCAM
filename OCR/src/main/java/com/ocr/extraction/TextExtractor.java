package com.ocr.extraction;

import com.ocr.config.AppConfig;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.Logger;

/**
 * Orchestrates text extraction from documents (PDF and DOCX).
 *
 * <p><b>Pipeline for PDFs:</b></p>
 * <ol>
 *   <li>Try PDFBox layout-aware extraction (fast, no OCR needed).</li>
 *   <li>If PDFBox yields insufficient text (scanned/image PDF), fall back to Tesseract OCR.</li>
 *   <li>Combine both sources if both produce useful content.</li>
 * </ol>
 *
 * <p><b>Pipeline for DOCX:</b> Direct text extraction via Apache POI.</p>
 */
public class TextExtractor {
    private static final Logger LOGGER = Logger.getLogger(TextExtractor.class.getName());

    private final PdfBoxExtractor pdfBoxExtractor;
    private final TesseractExtractor tesseractExtractor;
    private final DocxExtractor docxExtractor;
    private final ExcelExtractor excelExtractor;

    public TextExtractor() {
        this.pdfBoxExtractor = new PdfBoxExtractor();
        this.tesseractExtractor = new TesseractExtractor(
                AppConfig.getTesseractDataPath(),
                AppConfig.getOcrLanguage()
        );
        this.docxExtractor = new DocxExtractor();
        this.excelExtractor = new ExcelExtractor();
    }

    public TextExtractor(String tesseractDataPath, String language) {
        this.pdfBoxExtractor = new PdfBoxExtractor();
        this.tesseractExtractor = new TesseractExtractor(tesseractDataPath, language);
        this.docxExtractor = new DocxExtractor();
        this.excelExtractor = new ExcelExtractor();
    }

    /**
     * Extract text from any supported document.
     *
     * @param filePath path to the document
     * @return extracted text
     * @throws IOException if the file cannot be read
     */
    public String extractText(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }

        String extension = getExtension(file.getName());
        String text;

        switch (extension) {
            case "docx":
                text = docxExtractor.extract(file);
                break;
            case "pdf":
                text = extractFromPdf(file);
                break;
            case "xlsx":
            case "xls":
                LOGGER.info("Extracting Excel file: " + file.getName());
                text = excelExtractor.extract(file);
                break;
            default:
                throw new IOException("Unsupported file type: " + extension);
        }

        // CRITICAL FIX FOR UI HIGHLIGHTING:
        // JTextArea automatically converts "\r\n" to "\n" internally when setText() is called.
        // If we don't normalize it here BEFORE passing to FieldMatcher, all index offsets 
        // returned by matcher results will be shifted to the left by 1 char for every line!
        if (text != null) {
            return text.replace("\r\n", "\n");
        }
        return "";
    }

    /**
     * Check if Tesseract OCR is properly configured.
     */
    public boolean isTesseractConfigured() {
        return tesseractExtractor.isConfigured();
    }

    // ── PDF extraction pipeline ─────────────────────────────────────────

    private String extractFromPdf(File file) throws Exception {
        LOGGER.info("Starting PDF extraction: " + file.getName());

        int maxPages = AppConfig.getMaxPages();

        // Step 1: PDFBox extraction (fast, layout-aware — good for digitally-created PDFs)
        String pdfBoxText = "";
        try {
            pdfBoxText = pdfBoxExtractor.extract(file, maxPages);
            LOGGER.info("PDFBox extracted " + pdfBoxText.length() + " chars");
        } catch (Exception e) {
            LOGGER.warning("PDFBox extraction failed: " + e.getMessage());
        }

        // ── PRIORITY 2c: Fast path for digitally-born PDFs ────────────────────────
        // If PDFBox produces high-quality text (embedded vector text, not a scan),
        // skip Tesseract entirely.  This cuts processing from ~30s to <1s for
        // series like 30879-*, 14SW-*, and any fully digital PCB spec PDF.
        // "High quality" = ≥200 alphanum chars AND ≥1 PCB domain keyword.
        // ──────────────────────────────────────────────────────────────────────────
        if (pdfBoxExtractor.isHighQualityText(pdfBoxText)) {
            LOGGER.info("PDFBox fast-path: high-quality digital text — skipping Tesseract for "
                    + file.getName());
            return pdfBoxText;
        }

        // Step 2: Tesseract OCR — for scanned / image-based PDFs where PDFBox
        // found nothing or only low-quality text.
        String ocrText = "";
        if (tesseractExtractor.isConfigured()) {
            try {
                ocrText = tesseractExtractor.extract(file, maxPages);
                LOGGER.info("Tesseract extracted " + ocrText.length() + " chars");
            } catch (Exception e) {
                LOGGER.warning("Tesseract OCR failed: " + e.getMessage());
            }
        } else {
            LOGGER.warning("Tesseract not configured — using PDFBox text only");
        }

        // Step 3: Combine both sources — FieldMatcher will search across both
        return combineTexts(pdfBoxText, ocrText);
    }


    /**
     * Combine two text sources, avoiding duplicates.
     * If one source is clearly better, prefer it; otherwise merge both.
     */
    private String combineTexts(String pdfBoxText, String ocrText) {
        boolean hasPdfBox = pdfBoxText != null && !pdfBoxText.isBlank();
        boolean hasOcr = ocrText != null && !ocrText.isBlank();

        if (hasPdfBox && !hasOcr) {
            return pdfBoxText;
        }
        if (!hasPdfBox && hasOcr) {
            return ocrText;
        }
        if (!hasPdfBox) {
            return "";
        }

        // Both have content — combine with a separator
        return pdfBoxText.trim() + "\n---OCR SOURCE---\n" + ocrText.trim();
    }

    private static String getExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * Check if a file is a supported document type.
     */
    public static boolean isSupportedDocument(String filePath) {
        if (filePath == null) {
            return false;
        }
        String ext = getExtension(new File(filePath).getName());
        return "pdf".equals(ext) || "docx".equals(ext)
                || "xlsx".equals(ext) || "xls".equals(ext);
    }
}
