package com.ocr.extraction;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Zone-based ROI (Region of Interest) extraction for PCB specification sheets.
 *
 * <p>Technical drawings follow common layout conventions:</p>
 * <ul>
 *   <li>Title block at bottom-right (SAP number, customer, revision)</li>
 *   <li>Specification table in the middle area</li>
 *   <li>Notes/instructions on the left or bottom-left</li>
 * </ul>
 *
 * <p>Instead of OCR-ing the entire page at once (which drowns text in drawing noise),
 * this class crops the page into zones and produces sub-images that can be OCR'd
 * independently with optimal settings per zone.</p>
 *
 * <p>IMPORTANT: These zones are approximate and adaptive. Different PDFs may have
 * different layouts. The caller should always fall back to full-page OCR if zone
 * extraction yields weak results. Zone extraction is additive — it cannot make
 * things worse than full-page OCR.</p>
 */
public class ZoneExtractor {
    private static final Logger LOGGER = Logger.getLogger(ZoneExtractor.class.getName());

    /**
     * Represents a cropped zone from a page image.
     */
    public static class Zone {
        public final String name;
        public final BufferedImage image;
        public final int suggestedPsm;

        public Zone(String name, BufferedImage image, int suggestedPsm) {
            this.name = name;
            this.image = image;
            this.suggestedPsm = suggestedPsm;
        }
    }

    /**
     * Extract standard zones from a rendered page image.
     * Returns a list of zones, each with a suggested PSM for optimal OCR.
     *
     * @param pageImage the full rendered page image
     * @return list of zones (may be empty if the image is too small)
     */
    public static List<Zone> extractZones(BufferedImage pageImage) {
        List<Zone> zones = new ArrayList<>();

        if (pageImage == null) {
            return zones;
        }

        int width = pageImage.getWidth();
        int height = pageImage.getHeight();

        // Don't bother with zones if the image is very small
        if (width < 500 || height < 500) {
            LOGGER.info("Image too small for zone extraction: " + width + "x" + height);
            return zones;
        }

        boolean isLandscape = width > height * 1.2;

        if (isLandscape) {
            // ── Landscape layout (common for A3/A2 engineering drawings) ──

            // Title block: bottom-right 45% width × 22% height
            BufferedImage titleBlock = crop(pageImage,
                    (int)(width * 0.55), (int)(height * 0.78),
                    (int)(width * 0.45), (int)(height * 0.22));
            if (titleBlock != null) {
                zones.add(new Zone("TITLE_BLOCK", titleBlock, 6));
            }

            // Spec table: middle area — full width, 40% of height, starting at 25%
            BufferedImage specTable = crop(pageImage,
                    0, (int)(height * 0.20),
                    width, (int)(height * 0.45));
            if (specTable != null) {
                zones.add(new Zone("SPEC_TABLE", specTable, 6));
            }

            // Notes section: bottom-left 55% width × 30% height
            BufferedImage notes = crop(pageImage,
                    0, (int)(height * 0.65),
                    (int)(width * 0.55), (int)(height * 0.35));
            if (notes != null) {
                zones.add(new Zone("NOTES", notes, 4));
            }

            // Right margin (often has specs in engineering drawings)
            BufferedImage rightMargin = crop(pageImage,
                    (int)(width * 0.75), 0,
                    (int)(width * 0.25), (int)(height * 0.75));
            if (rightMargin != null) {
                zones.add(new Zone("RIGHT_MARGIN", rightMargin, 11));
            }

        } else {
            // ── Portrait layout (typical A4 spec sheets) ──

            // Top section (often has customer/project info)
            BufferedImage topSection = crop(pageImage,
                    0, 0,
                    width, (int)(height * 0.25));
            if (topSection != null) {
                zones.add(new Zone("TOP_SECTION", topSection, 6));
            }

            // Middle section — spec table
            BufferedImage middle = crop(pageImage,
                    0, (int)(height * 0.20),
                    width, (int)(height * 0.45));
            if (middle != null) {
                zones.add(new Zone("SPEC_TABLE", middle, 6));
            }

            // Bottom section — notes, remarks
            BufferedImage bottom = crop(pageImage,
                    0, (int)(height * 0.60),
                    width, (int)(height * 0.40));
            if (bottom != null) {
                zones.add(new Zone("NOTES_BOTTOM", bottom, 4));
            }
        }

        LOGGER.info("Extracted " + zones.size() + " zones (" +
                     (isLandscape ? "landscape" : "portrait") + " layout)");
        return zones;
    }

    /**
     * Check if a page image appears to be a technical drawing (vs. a simple spec sheet).
     * Technical drawings tend to be landscape, large, and have more "white space" (lines/graphics).
     *
     * @param pageImage the rendered page image
     * @return true if the page looks like an engineering drawing
     */
    public static boolean isTechnicalDrawing(BufferedImage pageImage) {
        if (pageImage == null) return false;

        int width = pageImage.getWidth();
        int height = pageImage.getHeight();

        // Landscape orientation is a strong signal
        if (width > height * 1.3) {
            return true;
        }

        // Large page dimensions (A3/A2 at high DPI)
        if (width > 4000 && height > 2500) {
            return true;
        }

        // Sample pixel density — drawings have lots of white space + thin lines
        int darkCount = 0;
        int sampleCount = 0;
        int step = Math.max(1, Math.min(width, height) / 200);
        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                int pixel = pageImage.getRGB(x, y) & 0xFF;
                if (pixel < 128) {
                    darkCount++;
                }
                sampleCount++;
            }
        }

        // Technical drawings typically have < 15% dark pixels (mostly white with thin lines)
        double darkRatio = (double) darkCount / sampleCount;
        return darkRatio < 0.15 && darkRatio > 0.02; // Between 2% and 15%
    }

    /**
     * Safely crop a sub-image from a source image.
     *
     * @return the cropped sub-image, or null if dimensions are invalid
     */
    private static BufferedImage crop(BufferedImage source, int x, int y, int w, int h) {
        // Clamp to image bounds
        x = Math.max(0, x);
        y = Math.max(0, y);
        w = Math.min(w, source.getWidth() - x);
        h = Math.min(h, source.getHeight() - y);

        if (w < 100 || h < 50) {
            return null; // Too small to be useful
        }

        try {
            return source.getSubimage(x, y, w, h);
        } catch (Exception e) {
            LOGGER.warning("Zone crop failed: " + e.getMessage());
            return null;
        }
    }
}
