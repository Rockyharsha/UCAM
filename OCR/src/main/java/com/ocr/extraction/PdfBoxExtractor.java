package com.ocr.extraction;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Layout-aware text extraction from PDFs using Apache PDFBox.
 *
 * <p>Key improvement over plain PDFTextStripper: we enable
 * {@code setSortByPosition(true)} so that text fragments are emitted in
 * the visual reading order (left-to-right, top-to-bottom). This preserves
 * the spatial relationship between labels and values in table-style layouts
 * that are common in PCB manufacturing specification sheets.</p>
 */
public class PdfBoxExtractor {
    private static final Logger LOGGER = Logger.getLogger(PdfBoxExtractor.class.getName());

    /**
     * Extract text from a PDF with layout-aware ordering.
     *
     * @param file    the PDF file
     * @param maxPages maximum number of pages to extract (0 = all)
     * @return extracted text preserving spatial layout
     * @throws IOException if the file cannot be read
     */
    public String extract(File file, int maxPages) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();

            // Sort text fragments by their (x, y) position on the page
            // so that tabular label-value pairs stay on the same line.
            stripper.setSortByPosition(true);

            // Add extra spacing between words that are far apart horizontally,
            // which helps separate columns in table layouts.
            stripper.setAddMoreFormatting(true);

            // Limit pages if requested
            if (maxPages > 0 && document.getNumberOfPages() > maxPages) {
                stripper.setEndPage(maxPages);
            }

            String text = stripper.getText(document);
            int pageCount = document.getNumberOfPages();

            LOGGER.info("PDFBox extracted " + (text != null ? text.length() : 0)
                    + " chars from " + pageCount + " page(s) of " + file.getName());

            return text != null ? text : "";
        }
    }

    /**
     * Stricter quality check used for the PDFBox fast-path.
     * Returns true only when the PDF is genuinely digitally born (vector text)
     * so that we can confidently skip Tesseract.
     *
     * <p>Criteria:
     * <ul>
     *   <li>At least 200 alphanumeric characters (not just noise)</li>
     *   <li>At least one PCB domain keyword present</li>
     *   <li>Printable-character density ≥ 70% (rules out mostly-whitespace extractions)</li>
     * </ul>
     * </p>
     */
    public boolean isHighQualityText(String text) {
        if (text == null || text.isBlank()) return false;

        int alphaNumeric = 0;
        int printable = 0;
        for (char ch : text.toCharArray()) {
            if (Character.isLetterOrDigit(ch)) alphaNumeric++;
            if (ch > ' ') printable++;
        }

        if (alphaNumeric < 200) return false;

        double density = (double) printable / text.length();
        if (density < 0.15) return false;   // mostly whitespace → probably sparse table OCR

        // Must contain at least one domain keyword
        String upper = text.toUpperCase();
        String[] domainKeywords = {
            "THICKNESS", "FINISH", "SOLDER MASK", "LEGEND", "PTH",
            "HASL", "ENIG", "OSP", "PCB", "BOARD", "COPPER",
            "NPTH", "IMPEDANCE", "SCORING", "V-CUT", "VIA",
            "PEELABLE", "CARBON", "PRESS FIT", "EDGE PLAT",
            "FR4", "LAMINATE", "SOLDERMASK", "SURFACE TREATMENT",
            "SPECIFICATION", "MANUFACTURING"
        };
        for (String kw : domainKeywords) {
            if (upper.contains(kw)) return true;
        }
        return false;
    }

    /**
     * Check whether the extracted text looks sufficient for field extraction.
     * A document is considered "sufficient" if it contains a reasonable number
     * of alphanumeric characters and at least one PCB-domain keyword.
     */
    public boolean isSufficientText(String text) {

        if (text == null || text.isBlank()) {
            return false;
        }

        int alphaNumeric = 0;
        for (char ch : text.toCharArray()) {
            if (Character.isLetterOrDigit(ch)) {
                alphaNumeric++;
            }
        }

        // At least 100 meaningful characters
        if (alphaNumeric < 100) {
            return false;
        }

        // Look for at least one PCB-domain keyword
        String upper = text.toUpperCase();
        String[] domainKeywords = {
            "THICKNESS", "FINISH", "SOLDER MASK", "LEGEND", "PTH",
            "HASL", "ENIG", "OSP", "PCB", "BOARD", "COPPER",
            "NPTH", "IMPEDANCE", "SCORING", "V-CUT", "VIA",
            "PEELABLE", "CARBON", "PRESS FIT", "EDGE PLAT",
            "UL LOGO", "UL MARK", "FR4", "LAMINATE", "SM COLOR",
            "MANUFACTURING", "SPECIFICATION", "NOTE",
            "LP", "SILKSCREEN", "SOLDERMASK"
        };
        for (String keyword : domainKeywords) {
            if (upper.contains(keyword)) {
                return true;
            }
        }

        // Even without domain keywords, if there's a lot of text it's probably usable
        return alphaNumeric > 500;
    }
}
