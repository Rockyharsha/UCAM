package com.ocr.extraction;

import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.Word;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Docstrum-based text-line detection for PCB specification sheets.
 *
 * <p>Docstrum (Document Spectrum) is O'Gorman's 1993 layout analysis algorithm that uses
 * K-nearest-neighbour analysis on character centroids to detect the dominant text angle
 * and group characters into text lines — entirely bottom-up, without assuming any
 * column/row structure.
 *
 * <h2>Why this matters for PCB spec sheets</h2>
 * <ul>
 *   <li>Japanese format: label on one line, values on the next.  Line grouping lets
 *       NumericExtractor search the ADJACENT line, not the full page.</li>
 *   <li>Table rows: "BOARD THICKNESS  1.0  1.2  1.6  2.0" — all on a single line.
 *       Without line grouping, the loose-window phase may grab numbers from unrelated rows.</li>
 *   <li>Multi-column layouts: prevents values from column B matching labels in column A.</li>
 * </ul>
 *
 * <h2>Algorithm summary</h2>
 * <ol>
 *   <li>Get word bounding boxes from Tess4J (word centroids ≈ connected components).</li>
 *   <li>For each word, find its K=5 nearest neighbours by Euclidean centroid distance.</li>
 *   <li>Collect all NN angles into a histogram; the dominant near-0° peak = within-line
 *       direction; the dominant near-90° peak = between-line direction.</li>
 *   <li>Connect words whose NN angle is within ±{@link #WITHIN_LINE_ANGLE_DEG}° of the
 *       within-line direction AND whose gap is ≤ {@link #MAX_WITHIN_LINE_GAP_FACTOR}×
 *       the median within-line spacing.</li>
 *   <li>Sort each connected component left-to-right, sort lines top-to-bottom.</li>
 * </ol>
 *
 * <h2>Output</h2>
 * The result is a list of {@link TextLine} objects.  Each line carries the ordered word
 * texts and its vertical centre — enough for the caller to inject structured markers into
 * the OCR text output.
 */
public class DocstrumAnalyzer {

    private static final Logger LOGGER = Logger.getLogger(DocstrumAnalyzer.class.getName());

    // ── Tuning constants ─────────────────────────────────────────────────────

    /** Number of nearest neighbours to consider per word. */
    private static final int K = 5;

    /**
     * Angular tolerance (degrees) for considering two words "within the same line".
     * 0° = perfectly horizontal; ±30° covers slight skew.
     */
    private static final double WITHIN_LINE_ANGLE_DEG = 30.0;

    /**
     * Maximum allowed gap between two within-line neighbours, expressed as a
     * multiplier of the estimated inter-character spacing.  Words more than
     * this far apart are treated as belonging to separate word groups / columns.
     */
    private static final double MAX_WITHIN_LINE_GAP_FACTOR = 4.5;

    /** Angular tolerance for classifying a neighbour as "within-line" during KNN. */
    private static final double WITHIN_LINE_ANGLE_RAD = Math.toRadians(WITHIN_LINE_ANGLE_DEG);

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Analyse the layout of a single page image and return an ordered list of
     * {@link TextLine} objects (top to bottom, each line left-to-right).
     *
     * @param image        the page image (grayscale or RGB)
     * @param tessDataPath path to Tesseract tessdata directory
     * @param language     Tesseract language (e.g. "eng")
     * @return ordered list of detected text lines, or empty list on failure
     */
    public static List<TextLine> analyzeLayout(
            BufferedImage image, String tessDataPath, String language) {

        // ── Step 1: Word-level bounding boxes ──
        List<Word> words = getWordBoxes(image, tessDataPath, language);
        if (words == null || words.size() < 2) {
            LOGGER.fine("Docstrum: fewer than 2 words — skipping layout analysis");
            return Collections.emptyList();
        }

        // Convert to internal WordNode list
        List<WordNode> nodes = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            Word w = words.get(i);
            if (w == null || w.getBoundingBox() == null) continue;
            nodes.add(new WordNode(i, w));
        }
        if (nodes.size() < 2) return Collections.emptyList();

        // ── Step 2: K nearest neighbours ──
        for (WordNode node : nodes) {
            computeKNN(node, nodes, K);
        }

        // ── Step 3: Dominant within-line angle from KNN angle histogram ──
        double withinLineAngle = estimateWithinLineAngle(nodes);
        LOGGER.fine("Docstrum: dominant within-line angle = "
                + String.format("%.1f°", Math.toDegrees(withinLineAngle)));

        // ── Step 4: Estimate typical within-line spacing ──
        double typicalSpacing = estimateTypicalSpacing(nodes, withinLineAngle);
        LOGGER.fine("Docstrum: estimated within-line spacing = "
                + String.format("%.1f px", typicalSpacing));

        // ── Step 5: Group words into lines using within-line connectivity ──
        List<TextLine> lines = groupIntoLines(nodes, withinLineAngle, typicalSpacing);

        LOGGER.info("Docstrum: detected " + lines.size() + " text lines from "
                + nodes.size() + " words");

        return lines;
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private static List<Word> getWordBoxes(
            BufferedImage image, String tessDataPath, String language) {
        try {
            Tesseract tess = new Tesseract();
            tess.setDatapath(tessDataPath);
            tess.setLanguage(language != null ? language : "eng");
            tess.setPageSegMode(11);               // sparse text
            tess.setVariable("load_system_dawg", "false");
            tess.setVariable("load_freq_dawg",   "false");
            return tess.getWords(image, ITessAPI.TessPageIteratorLevel.RIL_WORD);
        } catch (Exception e) {
            LOGGER.warning("Docstrum: Tesseract word-box call failed: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /** Populate node.neighbours with the K closest WordNodes by centroid distance. */
    private static void computeKNN(WordNode node, List<WordNode> all, int k) {
        List<NeighbourEdge> edges = new ArrayList<>();
        for (WordNode other : all) {
            if (other.id == node.id) continue;
            double dx = other.cx - node.cx;
            double dy = other.cy - node.cy;
            double dist = Math.sqrt(dx * dx + dy * dy);
            double angle = Math.atan2(dy, dx);  // in [-π, π]
            edges.add(new NeighbourEdge(other, dist, angle));
        }
        edges.sort(Comparator.comparingDouble(e -> e.dist));
        node.neighbours = edges.subList(0, Math.min(k, edges.size()));
    }

    /**
     * Build a histogram of all KNN angles in [0°, 180°) (folded — we don't
     * distinguish "left" from "right", only direction).
     * Returns the angle (radians) of the dominant near-horizontal peak.
     */
    private static double estimateWithinLineAngle(List<WordNode> nodes) {
        // 36 bins of 5° each covering 0°–180°
        int bins = 36;
        double binSize = Math.PI / bins;
        int[] hist = new int[bins];

        for (WordNode node : nodes) {
            for (NeighbourEdge e : node.neighbours) {
                // Fold angle into [0, π)
                double a = e.angle;
                if (a < 0) a += Math.PI;
                if (a >= Math.PI) a -= Math.PI;
                int bin = Math.min((int)(a / binSize), bins - 1);
                hist[bin]++;
            }
        }

        // Find peak bin in the "near-horizontal" range (0°–45° and 135°–180°)
        // These correspond to within-line neighbours in typical text layouts.
        int bestBin = 0;
        int bestCount = -1;
        for (int b = 0; b < bins; b++) {
            double angle = b * binSize;
            boolean nearHorizontal = angle < Math.toRadians(45)
                    || angle > Math.toRadians(135);
            if (nearHorizontal && hist[b] > bestCount) {
                bestCount = hist[b];
                bestBin = b;
            }
        }

        return bestBin * binSize + binSize / 2.0;  // bin centre angle
    }

    /** Compute the median distance among within-line KNN edges. */
    private static double estimateTypicalSpacing(
            List<WordNode> nodes, double withinLineAngle) {

        List<Double> spacings = new ArrayList<>();
        double tol = WITHIN_LINE_ANGLE_RAD;

        for (WordNode node : nodes) {
            for (NeighbourEdge e : node.neighbours) {
                double a = e.angle;
                if (a < 0) a += Math.PI;
                if (a >= Math.PI) a -= Math.PI;

                double angularDiff = Math.abs(a - withinLineAngle);
                if (angularDiff > Math.PI / 2) angularDiff = Math.PI - angularDiff;

                if (angularDiff <= tol) {
                    spacings.add(e.dist);
                }
            }
        }

        if (spacings.isEmpty()) return 50.0;  // sane default
        Collections.sort(spacings);
        return spacings.get(spacings.size() / 2);  // median
    }

    /**
     * Union-Find line grouping.
     * Two words A and B are in the same line if:
     * (a) B is a KNN of A with angle within ±WITHIN_LINE_ANGLE_DEG of withinLineAngle, AND
     * (b) their Euclidean distance ≤ MAX_WITHIN_LINE_GAP_FACTOR × typicalSpacing.
     */
    private static List<TextLine> groupIntoLines(
            List<WordNode> nodes, double withinLineAngle, double typicalSpacing) {

        // Union-Find
        int[] parent = new int[nodes.size()];
        for (int i = 0; i < parent.length; i++) parent[i] = i;

        double maxGap = MAX_WITHIN_LINE_GAP_FACTOR * typicalSpacing;
        double tol    = WITHIN_LINE_ANGLE_RAD;

        for (int ni = 0; ni < nodes.size(); ni++) {
            WordNode node = nodes.get(ni);
            for (NeighbourEdge e : node.neighbours) {
                if (e.dist > maxGap) continue;

                double a = e.angle;
                if (a < 0) a += Math.PI;
                if (a >= Math.PI) a -= Math.PI;

                double angularDiff = Math.abs(a - withinLineAngle);
                if (angularDiff > Math.PI / 2) angularDiff = Math.PI - angularDiff;

                if (angularDiff <= tol) {
                    union(parent, ni, e.target.id);
                }
            }
        }

        // Group nodes by their root
        Map<Integer, List<WordNode>> groups = new LinkedHashMap<>();
        for (int i = 0; i < nodes.size(); i++) {
            int root = find(parent, i);
            groups.computeIfAbsent(root, k -> new ArrayList<>()).add(nodes.get(i));
        }

        // Sort each group left-to-right (by cx), then all groups top-to-bottom (by group cy)
        List<TextLine> lines = new ArrayList<>();
        for (List<WordNode> group : groups.values()) {
            group.sort(Comparator.comparingDouble(n -> n.cx));
            List<String> words = group.stream()
                    .map(n -> n.word.getText() == null ? "" : n.word.getText().trim())
                    .filter(t -> !t.isEmpty())
                    .collect(Collectors.toList());
            if (words.isEmpty()) continue;

            // Bounding rectangle of the line
            int lineX = group.stream().mapToInt(n -> n.word.getBoundingBox().x).min().orElse(0);
            int lineY = group.stream().mapToInt(n -> n.word.getBoundingBox().y).min().orElse(0);
            int lineR = group.stream()
                    .mapToInt(n -> n.word.getBoundingBox().x + n.word.getBoundingBox().width)
                    .max().orElse(0);
            int lineB = group.stream()
                    .mapToInt(n -> n.word.getBoundingBox().y + n.word.getBoundingBox().height)
                    .max().orElse(0);

            double lineCy = (lineY + lineB) / 2.0;
            lines.add(new TextLine(words, new Rectangle(lineX, lineY, lineR - lineX, lineB - lineY), lineCy));
        }

        lines.sort(Comparator.comparingDouble(TextLine::getCy));
        return lines;
    }

    // ── Union-Find helpers ────────────────────────────────────────────────────

    private static int find(int[] parent, int x) {
        if (parent[x] != x) parent[x] = find(parent, parent[x]);
        return parent[x];
    }

    private static void union(int[] parent, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra != rb) parent[ra] = rb;
    }

    // ── Inner types ───────────────────────────────────────────────────────────

    private static class WordNode {
        final int  id;
        final Word word;
        final double cx, cy;              // centroid
        List<NeighbourEdge> neighbours = new ArrayList<>();

        WordNode(int id, Word word) {
            this.id   = id;
            this.word = word;
            Rectangle r = word.getBoundingBox();
            this.cx = r.x + r.width  / 2.0;
            this.cy = r.y + r.height / 2.0;
        }
    }

    private static class NeighbourEdge {
        final WordNode target;
        final double   dist;
        final double   angle;  // atan2(dy, dx) in [-π, π]

        NeighbourEdge(WordNode target, double dist, double angle) {
            this.target = target;
            this.dist   = dist;
            this.angle  = angle;
        }
    }

    // ── TextLine ─────────────────────────────────────────────────────────────

    /**
     * A logical text line detected by the Docstrum algorithm.
     * Words are ordered left-to-right.
     */
    public static class TextLine {
        private final List<String> words;
        private final Rectangle    bounds;
        private final double       cy;     // vertical centre pixel

        public TextLine(List<String> words, Rectangle bounds, double cy) {
            this.words  = Collections.unmodifiableList(words);
            this.bounds = bounds;
            this.cy     = cy;
        }

        /** The line's text, words joined by a single space. */
        public String getText() { return String.join(" ", words); }

        /** The ordered words on this line. */
        public List<String> getWords() { return words; }

        /** Pixel bounding rectangle of the line. */
        public Rectangle getBounds() { return bounds; }

        /** Vertical centre of this line in pixel coordinates. */
        public double getCy() { return cy; }

        @Override
        public String toString() {
            return "TextLine[y=" + (int)cy + " | " + getText() + "]";
        }
    }
}
