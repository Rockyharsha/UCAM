package com.ocr.extraction;

import com.ocr.config.AppConfig;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Tesseract OCR text extraction from PDF pages.
 *
 * <p>Enhanced pipeline for PCB technical drawings:</p>
 * <ol>
 *   <li>RAM-adaptive DPI selection (400–600) for high-quality rendering</li>
 *   <li>Zone-based ROI extraction — crops title block, spec table, notes section</li>
 *   <li>Per-zone PSM selection (PSM 6 for tables, PSM 4 for notes, PSM 11 for sparse text)</li>
 *   <li>Disabled English dictionary to prevent PCB term mangling (HASL→HASH, etc.)</li>
 *   <li>Morphological denoising + line removal via ImagePreprocessor</li>
 *   <li>Full-page PSM 11 fallback for scattered label layouts</li>
 * </ol>
 */
public class TesseractExtractor {
    private static final Logger LOGGER = Logger.getLogger(TesseractExtractor.class.getName());

    private final String dataPath;
    private final String language;

    public TesseractExtractor(String dataPath, String language) {
        this.dataPath = dataPath;
        this.language = language != null ? language : "eng";
    }

    /**
     * OCR all pages of a PDF and return the combined text.
     *
     * @param file     the PDF file
     * @param maxPages maximum pages to process (0 = all)
     * @return OCR text from all pages
     */
    public String extract(File file, int maxPages) throws IOException, TesseractException {
        if (dataPath == null || dataPath.isEmpty()) {
            throw new TesseractException("Tesseract data path not configured");
        }

        // Initialize OCR Spell Corrector
        com.ocr.correction.OcrCorrector.initialize();

        StringBuilder allText = new StringBuilder();

        try (PDDocument document = Loader.loadPDF(file)) {
            PDFRenderer renderer = new PDFRenderer(document);

            int pageCount = document.getNumberOfPages();
            int pagesToProcess = maxPages > 0 ? Math.min(pageCount, maxPages) : pageCount;

            for (int i = 0; i < pagesToProcess; i++) {
                LOGGER.info("OCRing page " + (i + 1) + " of " + pageCount + " [" + file.getName() + "]");

                // Choose DPI based on available RAM and page size
                int dpi = chooseDpi(document.getPage(i));
                LOGGER.info("  Rendering at " + dpi + " DPI");

                BufferedImage rawImage = renderer.renderImageWithDPI(i, dpi, ImageType.GRAY);

                // Apply image preprocessing (contrast, sharpening, thresholding)
                BufferedImage preprocessed = ImagePreprocessor.preprocessForOcr(rawImage);

                String pageText = "";

                // ━━━ Strategy 1: Zone-based extraction (if enabled) ━━━
                if (AppConfig.isZoneExtractionEnabled()) {
                    String zoneText = extractWithZones(rawImage, preprocessed);
                    if (!zoneText.isBlank()) {
                        pageText = zoneText;
                    }
                }

                // ━━━ Strategy 2: Full-page PSM 11 (sparse text) ━━━
                // Best for technical drawings with scattered labels
                {
                    Tesseract tess11 = createTesseract(11, false);
                    String sparseText = safeDoOcr(tess11, preprocessed);
                    if (scoreText(sparseText) > scoreText(pageText)) {
                        pageText = sparseText;
                        LOGGER.info("  PSM 11 (sparse text) produced better result");
                    }
                }

                // ━━━ Strategy 3: Full-page PSM 6 (uniform block) ━━━
                {
                    Tesseract tess6 = createTesseract(6, false);
                    String blockText = safeDoOcr(tess6, preprocessed);
                    if (scoreText(blockText) > scoreText(pageText)) {
                        pageText = blockText;
                        LOGGER.info("  PSM 6 (uniform block) produced better result");
                    }
                }

                // ━━━ Strategy 4: Full-page PSM 3 (fully automatic) ━━━
                if (isWeak(pageText)) {
                    LOGGER.info("  Still weak, trying PSM 3 (fully automatic)...");
                    Tesseract tess3 = createTesseract(3, false);
                    String text3 = safeDoOcr(tess3, preprocessed);
                    if (scoreText(text3) > scoreText(pageText)) {
                        pageText = text3;
                    }
                }

                // ━━━ Strategy 5: Aggressive preprocessing + PSM 6 ━━━
                if (isWeak(pageText) && ZoneExtractor.isTechnicalDrawing(rawImage)) {
                    LOGGER.info("  Technical drawing with weak text, trying aggressive preprocessing...");
                    BufferedImage aggressive = ImagePreprocessor.preprocessAggressive(rawImage);
                    Tesseract tessAgg = createTesseract(6, false);
                    String aggText = safeDoOcr(tessAgg, aggressive);
                    if (scoreText(aggText) > scoreText(pageText)) {
                        pageText = aggText;
                    }
                }

                // ━━━ Strategy 6: 2x upscale as last resort ━━━
                if (isWeak(pageText)) {
                    LOGGER.info("  Last resort: 2x upscale with light preprocessing...");
                    BufferedImage upscaled = upscale(rawImage, 2);
                    if (upscaled != rawImage) {
                        BufferedImage upPreprocessed = ImagePreprocessor.preprocessLight(upscaled);
                        Tesseract tessUp = createTesseract(11, false);
                        String upscaledText = safeDoOcr(tessUp, upPreprocessed);
                        if (scoreText(upscaledText) > scoreText(pageText)) {
                            pageText = upscaledText;
                        }
                    }
                }

                // ━━━ Combine all zone texts if zone extraction was used ━━━
                // Zone text may contain unique content not in full-page scan
                if (AppConfig.isZoneExtractionEnabled()) {
                    String zoneText = extractWithZones(rawImage, preprocessed);
                    if (!zoneText.isBlank() && !pageText.contains(zoneText.substring(0, Math.min(50, zoneText.length())))) {
                        // Zone text has content not in the main text — append it
                        pageText = pageText + "\n---ZONE SUPPLEMENT---\n" + zoneText;
                    }
                }

                // ━━━ Circle Detection: Japanese spec-sheet selection indicator ━━━
                // For scanned PDFs, the selected value from a row (t1.0 t1.2 t1.6 t2.0)
                // is indicated by a circle drawn around it.  OCR misses the circle graphic.
                // We use Tess4J's word-level bounding boxes + oval perimeter pixel analysis
                // to find which candidate has an ink ring around it.
                //
                // This runs on rawImage (not preprocessed) because preprocessing can
                // thin or break the circle stroke, reducing detection accuracy.
                // The detection is lightweight and only triggers when 2+ thickness candidates
                // are present on the page.
                if (pageText != null && !pageText.isBlank()) {
                    try {
                        String circled = CircleDetector.detectCircledThicknessValue(
                                rawImage, dataPath, language);
                        if (circled != null) {
                            // Verify OCR actually saw this word (prevents injecting a phantom)
                            String circledClean = circled.trim().replace(',', '.');
                            if (pageText.contains(circledClean)
                                    || pageText.contains(circledClean.replace("t", "").replace("T", ""))) {
                                pageText = pageText + "\n---CIRCLED:" + circledClean + "---\n";
                                LOGGER.info("Circle detection injected marker: ---CIRCLED:"
                                        + circledClean + "---");
                            }
                        }
                    } catch (Exception ex) {
                        // Circle detection is best-effort — never block normal OCR flow
                        LOGGER.warning("Circle detection failed (non-fatal): " + ex.getMessage());
                    }
                }

                // ━━━ Docstrum Layout Analysis: text-line grouping ━━━
                // After circle detection, run Docstrum K-NN line grouping on the raw image.
                // This produces ---DOCLINE:--- markers that downstream matchers can use for
                // line-aware value searching — preventing a thickness value from a completely
                // different table row matching the anchor keyword.
                //
                // Only injected when we got at least a few Docstrum lines (avoids polluting
                // text from single-block documents with unnecessary markers).
                if (pageText != null && !pageText.isBlank()) {
                    try {
                        List<DocstrumAnalyzer.TextLine> docLines =
                                DocstrumAnalyzer.analyzeLayout(rawImage, dataPath, language);

                        if (docLines.size() >= 3) {  // only meaningful for multi-line pages
                            StringBuilder docMarkers = new StringBuilder("\n---DOCSTRUM_START---\n");
                            for (DocstrumAnalyzer.TextLine line : docLines) {
                                String lineText = line.getText().trim();
                                if (!lineText.isEmpty()) {
                                    docMarkers.append("---DOCLINE:").append(lineText).append("---\n");
                                }
                            }
                            docMarkers.append("---DOCSTRUM_END---\n");
                            pageText = pageText + docMarkers.toString();
                            LOGGER.info("Docstrum injected " + docLines.size() + " line markers");
                        }
                    } catch (Exception ex) {
                        LOGGER.warning("Docstrum analysis failed (non-fatal): " + ex.getMessage());
                    }
                }

                if (pageText != null && !pageText.isBlank()) {
                    if (allText.length() > 0) {
                        allText.append("\n---PAGE BREAK---\n");
                    }
                    allText.append(pageText);
                }
            }
        }

        LOGGER.info("Tesseract extracted " + allText.length() + " chars from " + file.getName());
        return allText.toString();
    }

    /**
     * OCR a single pre-rendered image (used for direct-file fallback).
     */
    public String extractFromFile(File file) {
        try {
            Tesseract tesseract = createTesseract(6, false);
            String text = tesseract.doOCR(file);
            LOGGER.info("Direct file OCR: " + (text != null ? text.length() : 0) + " chars");
            return text != null ? text : "";
        } catch (Exception ex) {
            LOGGER.warning("Direct file OCR failed: " + ex.getMessage());
            return "";
        }
    }

    /**
     * Check if Tesseract is properly configured.
     */
    public boolean isConfigured() {
        if (dataPath == null || dataPath.isEmpty()) {
            return false;
        }
        File tessdata = new File(dataPath);
        return tessdata.exists() && tessdata.isDirectory();
    }

    // ── Zone-based extraction ───────────────────────────────────────────

    /**
     * Extract text from each zone independently with optimal PSM per zone.
     */
    private String extractWithZones(BufferedImage rawImage, BufferedImage preprocessed) {
        List<ZoneExtractor.Zone> zones = ZoneExtractor.extractZones(preprocessed);
        if (zones.isEmpty()) {
            return "";
        }

        StringBuilder zoneText = new StringBuilder();

        for (ZoneExtractor.Zone zone : zones) {
            Tesseract tesseract = createTesseract(zone.suggestedPsm, false);
            String text = safeDoOcr(tesseract, zone.image);

            if (text != null && !text.isBlank() && scoreText(text) > 30) {
                LOGGER.info("  Zone '" + zone.name + "' (PSM " + zone.suggestedPsm + "): " +
                           text.length() + " chars, score " + scoreText(text));
                zoneText.append("---").append(zone.name).append("---\n");
                zoneText.append(text.trim()).append("\n");
            }
        }

        return zoneText.toString();
    }

    // ── Tesseract instance creation ─────────────────────────────────────

    /**
     * Create a configured Tesseract instance.
     *
     * @param pageSegMode  page segmentation mode (3, 4, 6, 11, 12)
     * @param numericOnly  if true, whitelist only digit characters (for thickness fields)
     */
    private Tesseract createTesseract(int pageSegMode, boolean numericOnly) {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(dataPath);
        tesseract.setLanguage(language);

        // LSTM engine mode (mode 1) — best accuracy for modern Tesseract
        tesseract.setOcrEngineMode(1);

        // Page segmentation mode — configurable per zone/pass
        tesseract.setPageSegMode(pageSegMode);

        // Preserve spacing between words (important for table layouts)
        tesseract.setVariable("preserve_interword_spaces", "1");

        // Tell Tesseract the image DPI so it doesn't guess wrong
        tesseract.setVariable("user_defined_dpi", "600");

        // ── Dictionary control ──
        if (AppConfig.isDictionaryDisabled()) {
            // Disable English dictionary — prevents PCB terms being "corrected"
            // e.g., HASL → HASH, NPTH → NORTH, ENIG → ENIGMA
            tesseract.setVariable("load_system_dawg", "0");
            tesseract.setVariable("load_freq_dawg", "0");
        }

        // ── Character whitelisting ──
        if (numericOnly) {
            // For numeric fields (thickness, dimensions)
            tesseract.setVariable("tessedit_char_whitelist", "0123456789.,+-mm ");
        } else {
            // Full charset for text fields — include all chars found in PCB specs
            tesseract.setVariable("tessedit_char_whitelist",
                    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
                    + " .,;:/-+()[]{}=*@#&!?><'\"_%$^~\\|");
        }

        return tesseract;
    }

    // ── DPI selection ───────────────────────────────────────────────────

    /**
     * Choose render DPI based on page dimensions AND available RAM.
     *
     * <p>RAM-adaptive: checks how much heap memory is available and reduces
     * DPI if memory is tight. This ensures the app works on both 16GB laptops
     * and smaller-RAM desktops.</p>
     */
    private int chooseDpi(PDPage page) {
        int baseDpi = AppConfig.getOcrDpiBase();
        int maxMegapixels = AppConfig.getOcrMaxMegapixels();

        PDRectangle box = page.getCropBox() != null ? page.getCropBox() : page.getMediaBox();
        float pageWidthInches = box.getWidth() / 72.0f;
        float pageHeightInches = box.getHeight() / 72.0f;

        // ── RAM-adaptive DPI reduction ──
        Runtime rt = Runtime.getRuntime();
        long freeMemMB = (rt.maxMemory() - rt.totalMemory() + rt.freeMemory()) / (1024 * 1024);

        int dpi = baseDpi;
        if (freeMemMB < 512) {
            // Very tight memory — use minimum viable DPI
            dpi = Math.min(dpi, 300);
            LOGGER.warning("Low memory (" + freeMemMB + "MB free), reducing DPI to " + dpi);
        } else if (freeMemMB < 1024) {
            dpi = Math.min(dpi, 400);
            LOGGER.info("Moderate memory (" + freeMemMB + "MB free), DPI capped at " + dpi);
        }
        // Otherwise use the configured baseDpi

        // ── Page-size adaptive ──
        float area = box.getWidth() * box.getHeight();
        if (area > 900_000) {
            // Very large page (A2/A1 engineering drawing) — may need to reduce
            dpi = Math.min(dpi, 450);
        }

        // ── Megapixel guard ──
        long pixelCount = (long)(pageWidthInches * dpi) * (long)(pageHeightInches * dpi);
        long megapixels = pixelCount / 1_000_000;
        if (megapixels > maxMegapixels) {
            // Scale down DPI to fit within the megapixel limit
            double scale = Math.sqrt((double) maxMegapixels * 1_000_000 / pixelCount);
            dpi = (int)(dpi * scale);
            dpi = Math.max(dpi, 200); // Absolute minimum
            LOGGER.info("DPI reduced to " + dpi + " to stay within " + maxMegapixels + " MP limit");
        }

        return dpi;
    }

    // ── OCR helpers ─────────────────────────────────────────────────────

    private String safeDoOcr(Tesseract tesseract, BufferedImage image) {
        if (image == null || image.getWidth() < 10 || image.getHeight() < 10) {
            return "";
        }
        try {
            String rawText = tesseract.doOCR(image);
            if (rawText == null || rawText.isBlank()) return "";
            return com.ocr.correction.OcrCorrector.correctText(rawText);
        } catch (TesseractException e) {
            LOGGER.warning("OCR pass failed: " + e.getMessage());
            return "";
        }
    }

    private BufferedImage upscale(BufferedImage image, int factor) {
        if (image == null) {
            return null;
        }
        int newW = image.getWidth() * factor;
        int newH = image.getHeight() * factor;

        // Guard against excessively large images
        long maxPixels = AppConfig.getOcrMaxMegapixels() * 1_000_000L;
        if ((long) newW * newH > maxPixels) {
            LOGGER.info("  Skipping upscale — would exceed " + AppConfig.getOcrMaxMegapixels() + " MP");
            return image;
        }

        BufferedImage scaled = new BufferedImage(newW, newH, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(image, 0, 0, newW, newH, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    /** Quick heuristic to decide if OCR text is "weak" (too little useful content).
     *
     * <p>Threshold is 80 — a page with at least one domain keyword (score +80)
     * or ~80 alphanumeric characters is considered usable. The old value of 150
     * was too high and caused valid sparse-text PCB spec pages to be re-run
     * through aggressive preprocessing unnecessarily.</p>
     */
    private boolean isWeak(String text) {
        return scoreText(text) < 80;
    }

    /** Score OCR text by counting alphanumeric chars + domain keyword bonuses. */
    private int scoreText(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }

        int score = 0;
        for (char ch : text.toCharArray()) {
            if (Character.isLetterOrDigit(ch)) {
                score++;
            }
        }

        String upper = text.toUpperCase();
        String[] keywords = {
            "THICKNESS", "FINISH", "HASL", "ENIG", "OSP",
            "PTH", "NPTH", "SOLDER MASK", "LEGEND", "PRESS FIT",
            "IMPEDANCE", "VIA", "SCORING", "CARBON", "PEELABLE",
            "UL", "EDGE PLAT", "FR4", "PCB", "BOARD",
            "COPPER", "NOTE", "SPECIFICATION", "MANUFACTURING",
            "GREEN", "WHITE", "BLACK", "RED", "BLUE",
            "SOLDERMASK", "SILKSCREEN", "LP ", "SM ",
            "REQUIRED", "COLOUR", "COLOR"
        };
        for (String kw : keywords) {
            if (upper.contains(kw)) {
                score += 80;
            }
        }
        return score;
    }
}
