package com.ocr.extraction;

import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.Word;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Detects visually circled/selected values in scanned PCB spec sheet images.
 *
 * <p>Japanese PCB spec sheets (e.g. Shindegen) indicate the selected option from a row
 * of choices by drawing a circle (oval) around it:
 * <pre>
 *   t1.0   t1.2   [t1.6]   t2.0      ([ ] = circle drawn in the original scan)
 * </pre>
 *
 * <p>When OCR cannot render the circle as parentheses (common for scanned PDFs),
 * this class uses Tess4J word-level bounding boxes combined with perimeter pixel-density
 * analysis to determine which candidate word has a dark oval ring around it.
 *
 * <h2>Algorithm</h2>
 * <ol>
 *   <li>Run Tesseract at word-level (RIL_WORD) to get bounding boxes for each word.</li>
 *   <li>Filter words matching the thickness-candidate pattern (e.g. {@code t1.6}, {@code 1.6}).</li>
 *   <li>For each candidate, expand its bounding box outward by {@code RING_MARGIN} pixels
 *       and sample dark pixels along the expanded perimeter.</li>
 *   <li>The candidate with the highest dark-pixel ratio AND ratio > {@code CIRCLE_THRESHOLD}
 *       is considered circled and returned as the selected value.</li>
 * </ol>
 *
 * <h2>Robustness notes</h2>
 * <ul>
 *   <li>Margin is adaptive: inner = 30% of word dims, outer = 70% — the ring is expected
 *       to lie in this band (not inside the text, not far outside it).</li>
 *   <li>Samples 180 points uniformly around the oval at each radius for statistical stability.</li>
 *   <li>Requires a 20% gap between the best and second-best candidate to avoid spurious
 *       detection when scan quality is poor.</li>
 * </ul>
 */
public class CircleDetector {

    private static final Logger LOGGER = Logger.getLogger(CircleDetector.class.getName());

    /** Minimum fraction of sampled perimeter pixels that must be dark to call it a circle. */
    private static final double CIRCLE_THRESHOLD = 0.40;

    /**
     * The required gap between the best-scoring candidate and the second-best,
     * expressed as a fraction of total samples.
     * Prevents false positives when every candidate has similar "noisy" perimeters.
     */
    private static final double MIN_GAP = 0.15;

    /** Fraction of word half-dim to use as the inner ring radius offset. */
    private static final double RING_INNER = 0.30;

    /** Fraction of word half-dim to use as the outer ring radius offset. */
    private static final double RING_OUTER = 0.80;

    /** Number of angular sample points on the perimeter oval. */
    private static final int SAMPLES = 180;

    /** Grayscale intensity threshold — below this = "dark" (ink). */
    private static final int DARK_THRESHOLD = 140;

    /**
     * Pattern matching typical PCB thickness candidate tokens:
     * t1.0, t1.6, 1.6, 2.0 etc.
     * Deliberately broad to cover OCR variants like "t1,6".
     */
    private static final Pattern THICKNESS_CANDIDATE = Pattern.compile(
        "(?i)^t?[0-9]+[.,][0-9]+$"
    );

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Analyse a page image and return the text of the word that appears to be
     * circled/enclosed by a drawn oval, or {@code null} if no clear circled word
     * is found (either no candidates, or the scan quality is too low to distinguish).
     *
     * <p>Only words matching {@link #THICKNESS_CANDIDATE} are analysed — this keeps
     * the scope narrow so we never accidentally mis-identify random text as "circled".
     *
     * @param image       the page image (grayscale recommended; RGB also works)
     * @param tessDataPath path to the Tesseract tessdata directory
     * @param language    Tesseract language model (e.g. "eng")
     * @return the selected (circled) word text, e.g. {@code "t1.6"}, or {@code null}
     */
    public static String detectCircledThicknessValue(
            BufferedImage image, String tessDataPath, String language) {

        if (image == null) return null;

        // ── Step 1: Get word-level bounding boxes from Tesseract ──
        List<Word> words;
        try {
            Tesseract tess = new Tesseract();
            tess.setDatapath(tessDataPath);
            tess.setLanguage(language != null ? language : "eng");
            tess.setPageSegMode(11);  // sparse text — good for spec sheets
            // Disable dictionary to avoid mangling "t1.6" → "t1,6" etc.
            tess.setVariable("load_system_dawg", "false");
            tess.setVariable("load_freq_dawg",   "false");
            words = tess.getWords(image, ITessAPI.TessPageIteratorLevel.RIL_WORD);
        } catch (Exception e) {
            LOGGER.warning("CircleDetector: Tesseract word-box call failed: " + e.getMessage());
            return null;
        }

        if (words == null || words.isEmpty()) {
            LOGGER.fine("CircleDetector: no words returned by Tesseract");
            return null;
        }

        // ── Step 2: Filter to thickness candidates ──
        List<WordCandidate> candidates = new ArrayList<>();
        for (Word w : words) {
            String text = w.getText() == null ? "" : w.getText().trim();
            if (THICKNESS_CANDIDATE.matcher(text).matches()) {
                candidates.add(new WordCandidate(text, w.getBoundingBox()));
            }
        }

        if (candidates.isEmpty()) {
            LOGGER.fine("CircleDetector: no thickness candidates in word list");
            return null;
        }
        if (candidates.size() == 1) {
            // Only one candidate — can't use comparative scoring, skip detection
            return null;
        }

        LOGGER.info("CircleDetector: found " + candidates.size()
                + " thickness candidates: " + candidateNames(candidates));

        // ── Step 3: Score each candidate by dark-pixel density on its oval perimeter ──
        // Convert to grayscale once for efficiency
        BufferedImage gray = toGrayscale(image);

        double bestScore  = -1;
        double secondBest = -1;
        WordCandidate best = null;

        for (WordCandidate c : candidates) {
            double score = computeRingScore(gray, c.box);
            LOGGER.fine("CircleDetector: '" + c.text + "' ring score = "
                    + String.format("%.3f", score));
            if (score > bestScore) {
                secondBest = bestScore;
                bestScore  = score;
                best       = c;
            } else if (score > secondBest) {
                secondBest = score;
            }
        }

        if (best == null) return null;

        // ── Step 4: Apply thresholds ──
        double gap = bestScore - secondBest;
        LOGGER.info("CircleDetector: best='" + best.text
                + "' score=" + String.format("%.3f", bestScore)
                + " gap=" + String.format("%.3f", gap));

        if (bestScore < CIRCLE_THRESHOLD) {
            LOGGER.info("CircleDetector: best score below threshold ("
                    + CIRCLE_THRESHOLD + ") — no confident circle detected");
            return null;
        }
        if (gap < MIN_GAP) {
            LOGGER.info("CircleDetector: gap (" + String.format("%.3f", gap)
                    + ") too small — ambiguous, skipping detection");
            return null;
        }

        LOGGER.info("CircleDetector: circled value detected → '" + best.text + "'");
        return best.text;
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    /**
     * Compute the dark-pixel ratio along the oval perimeter band for a given word box.
     *
     * <p>We sample two oval rings — at RING_INNER and RING_OUTER scale factors —
     * and take the MAXIMUM of the two ratios. This makes the detector robust to
     * uncertainty about the exact radius of the drawn circle.
     */
    private static double computeRingScore(BufferedImage gray, Rectangle box) {
        int cx = box.x + box.width  / 2;
        int cy = box.y + box.height / 2;

        // Inner and outer oval radii around the word box
        int rxInner = (int)(box.width  / 2.0 + box.width  * RING_INNER);
        int ryInner = (int)(box.height / 2.0 + box.height * RING_INNER);
        int rxOuter = (int)(box.width  / 2.0 + box.width  * RING_OUTER);
        int ryOuter = (int)(box.height / 2.0 + box.height * RING_OUTER);

        double scoreInner = sampleOvalPerimeter(gray, cx, cy, rxInner, ryInner);
        double scoreOuter = sampleOvalPerimeter(gray, cx, cy, rxOuter, ryOuter);

        // Also try intermediate radii to increase chance of hitting the circle stroke
        int rxMid = (rxInner + rxOuter) / 2;
        int ryMid = (ryInner + ryOuter) / 2;
        double scoreMid = sampleOvalPerimeter(gray, cx, cy, rxMid, ryMid);

        return Math.max(scoreInner, Math.max(scoreMid, scoreOuter));
    }

    /**
     * Sample {@link #SAMPLES} uniformly-spaced points around an oval and
     * return the fraction that are dark (grayscale < {@link #DARK_THRESHOLD}).
     */
    private static double sampleOvalPerimeter(
            BufferedImage gray, int cx, int cy, int rx, int ry) {

        int w = gray.getWidth();
        int h = gray.getHeight();
        int dark  = 0;
        int valid = 0;

        for (int i = 0; i < SAMPLES; i++) {
            double angle = 2.0 * Math.PI * i / SAMPLES;
            int px = (int)Math.round(cx + rx * Math.cos(angle));
            int py = (int)Math.round(cy + ry * Math.sin(angle));

            if (px >= 0 && px < w && py >= 0 && py < h) {
                valid++;
                int pixel = gray.getRGB(px, py) & 0xFF;  // grayscale: R == G == B
                if (pixel < DARK_THRESHOLD) dark++;
            }
        }

        return valid > 0 ? (double) dark / valid : 0.0;
    }

    /**
     * Convert an image to single-channel grayscale using standard luminosity weights.
     * If the image is already single-channel (TYPE_BYTE_GRAY), returns it as-is.
     */
    private static BufferedImage toGrayscale(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_BYTE_GRAY
                || src.getType() == BufferedImage.TYPE_USHORT_GRAY) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage gray = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        java.awt.Graphics2D g = gray.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return gray;
    }

    private static String candidateNames(List<WordCandidate> list) {
        StringBuilder sb = new StringBuilder("[");
        for (WordCandidate c : list) sb.append(c.text).append(", ");
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("]");
        return sb.toString();
    }

    // ── Inner record ─────────────────────────────────────────────────────────

    private static class WordCandidate {
        final String    text;
        final Rectangle box;

        WordCandidate(String text, Rectangle box) {
            this.text = text;
            this.box  = box;
        }
    }
}
