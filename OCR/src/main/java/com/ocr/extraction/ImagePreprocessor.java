package com.ocr.extraction;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.logging.Logger;

/**
 * Image preprocessing pipeline to improve OCR accuracy on scanned PCB
 * manufacturing specification sheets.
 *
 * <p>Common issues in these PDFs:</p>
 * <ul>
 *   <li>Low contrast between text and background</li>
 *   <li>Faint/light grey text in NOTES sections</li>
 *   <li>Noise from scanner artifacts or grid lines</li>
 *   <li>Colored backgrounds behind text blocks</li>
 *   <li>Small text in dense specification tables</li>
 *   <li>Drill-hole patterns mistaken for punctuation (dots)</li>
 *   <li>Circuit traces/lines misread as L, I, 1, |</li>
 * </ul>
 *
 * <p>Full pipeline:
 * grayscale → contrast enhancement → sharpening → adaptive binarization
 *          → morphological opening → line removal → small-component removal.</p>
 *
 * <p>All operations use pure Java AWT — no OpenCV dependency required.</p>
 */
public class ImagePreprocessor {
    private static final Logger LOGGER = Logger.getLogger(ImagePreprocessor.class.getName());

    /**
     * Apply the full preprocessing pipeline for OCR optimization.
     *
     * @param image the raw rendered page image
     * @return preprocessed image optimized for Tesseract OCR
     */
    public static BufferedImage preprocessForOcr(BufferedImage image) {
        if (image == null) {
            return null;
        }

        LOGGER.fine("Preprocessing image: " + image.getWidth() + "x" + image.getHeight());

        // Step 1: Ensure grayscale
        BufferedImage gray = toGrayscale(image);

        // Step 2: Enhance contrast (helps faint text in NOTES sections)
        BufferedImage enhanced = enhanceContrast(gray);

        // Step 3: Light sharpening to crisp up text edges
        BufferedImage sharpened = sharpen(enhanced);

        // Step 4: Adaptive thresholding for mixed content pages
        if (isLowContrast(sharpened)) {
            LOGGER.fine("Low contrast detected, applying adaptive threshold");
            sharpened = adaptiveThreshold(sharpened);
        }

        // We DO NOT use morphological opening here. While it cleans noise, 
        // a 5x5 kernel completely erases thin CAD fonts (3-4px thick) at 500 DPI.
        BufferedImage cleaned = sharpened;

        // Step 5: Remove very long thin lines (table borders, circuit traces)
        // Set to 150px to ensure it doesn't accidentally erase tall letters like 'I', 'l'
        cleaned = removeLines(cleaned, 150);

        // Step 6: Remove very small connected components (tick marks, drill debris)
        // Area 15 is safe (a 4x4 period is 16px).
        cleaned = removeSmallComponents(cleaned, 15);

        return cleaned;
    }

    /**
     * Aggressive preprocessing for technical drawings with heavy noise.
     * Applies stronger denoising and line removal.
     */
    public static BufferedImage preprocessAggressive(BufferedImage image) {
        if (image == null) return null;

        BufferedImage gray = toGrayscale(image);
        BufferedImage enhanced = enhanceContrast(gray);
        BufferedImage sharpened = sharpen(enhanced);
        BufferedImage binary = adaptiveThreshold(sharpened);

        // Morphological opening (radius 1 only to avoid completely destroying text)
        BufferedImage cleaned = morphologicalOpen(binary, 1);

        // Aggressive line removal (threshold 80px)
        cleaned = removeLines(cleaned, 80);

        // Remove small components (threshold 20px area)
        cleaned = removeSmallComponents(cleaned, 20);

        return cleaned;
    }

    /**
     * Light preprocessing — just grayscale + contrast. Preserves more detail
     * for pages where aggressive binarization would hurt.
     */
    public static BufferedImage preprocessLight(BufferedImage image) {
        if (image == null) return null;
        BufferedImage gray = toGrayscale(image);
        return enhanceContrast(gray);
    }

    /**
     * Convert image to 8-bit grayscale if it isn't already.
     */
    public static BufferedImage toGrayscale(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_BYTE_GRAY) {
            return image;
        }
        BufferedImage gray = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = gray.createGraphics();
        try {
            g.drawImage(image, 0, 0, null);
        } finally {
            g.dispose();
        }
        return gray;
    }

    /**
     * Enhance contrast using histogram stretching.
     * Maps the actual min/max intensity range to full 0-255 range.
     * This makes faint text much more readable.
     */
    public static BufferedImage enhanceContrast(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // Find actual min/max intensity (ignoring extreme outliers)
        int[] histogram = new int[256];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y) & 0xFF;
                histogram[pixel]++;
            }
        }

        int totalPixels = width * height;
        int cutoff = (int) (totalPixels * 0.001); // Ignore bottom/top 0.1% (reduced from 0.5% to preserve sparse faint text)

        int minIntensity = 0;
        int count = 0;
        for (int i = 0; i < 256; i++) {
            count += histogram[i];
            if (count > cutoff) {
                minIntensity = i;
                break;
            }
        }

        int maxIntensity = 255;
        count = 0;
        for (int i = 255; i >= 0; i--) {
            count += histogram[i];
            if (count > cutoff) {
                maxIntensity = i;
                break;
            }
        }

        // Avoid division by zero
        if (maxIntensity <= minIntensity) {
            return image;
        }

        // Stretch the histogram
        double scale = 255.0 / (maxIntensity - minIntensity);
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y) & 0xFF;
                int stretched = (int) ((pixel - minIntensity) * scale);
                stretched = Math.max(0, Math.min(255, stretched));
                int rgb = (stretched << 16) | (stretched << 8) | stretched;
                result.setRGB(x, y, rgb | 0xFF000000);
            }
        }

        LOGGER.fine("Contrast enhanced: [" + minIntensity + "-" + maxIntensity + "] → [0-255]");
        return result;
    }

    /**
     * Apply a light sharpening kernel to crisp up text edges.
     * Uses a mild unsharp mask — enough to help OCR without amplifying noise.
     */
    public static BufferedImage sharpen(BufferedImage image) {
        float[] kernel = {
             0,   -0.5f,  0,
            -0.5f, 3.0f, -0.5f,
             0,   -0.5f,  0
        };
        ConvolveOp op = new ConvolveOp(new Kernel(3, 3, kernel),
                ConvolveOp.EDGE_NO_OP, null);
        return op.filter(image, null);
    }

    /**
     * Simple adaptive thresholding for mixed-content pages.
     * Uses a local mean approach: for each pixel, if it's darker than
     * the average of its neighborhood minus a constant, it's black; else white.
     *
     * <p>This handles pages with uneven illumination or colored backgrounds
     * much better than a global threshold.</p>
     */
    public static BufferedImage adaptiveThreshold(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int blockSize = 31; // Neighborhood size
        int constant = 15;  // Threshold bias

        // Build integral image for fast local mean computation
        long[][] integral = new long[height + 1][width + 1];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y) & 0xFF;
                integral[y + 1][x + 1] = pixel + integral[y][x + 1]
                        + integral[y + 1][x] - integral[y][x];
            }
        }

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        int halfBlock = blockSize / 2;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int x1 = Math.max(0, x - halfBlock);
                int y1 = Math.max(0, y - halfBlock);
                int x2 = Math.min(width - 1, x + halfBlock);
                int y2 = Math.min(height - 1, y + halfBlock);

                int area = (x2 - x1 + 1) * (y2 - y1 + 1);
                long sum = integral[y2 + 1][x2 + 1] - integral[y1][x2 + 1]
                        - integral[y2 + 1][x1] + integral[y1][x1];
                int mean = (int) (sum / area);

                int pixel = image.getRGB(x, y) & 0xFF;
                
                // For adaptive thresholding, we want to ensure we don't hollow out thick black text.
                // So if the pixel itself is already very dark (e.g. < 60), it's automatically black.
                int output;
                if (pixel < 60) {
                    output = 0;
                } else {
                    output = (pixel < mean - constant) ? 0 : 255;
                }
                
                int rgb = (output << 16) | (output << 8) | output;
                result.setRGB(x, y, rgb | 0xFF000000);
            }
        }

        return result;
    }

    // ── NEW: Morphological Operations ──────────────────────────────────

    /**
     * Morphological opening (erosion followed by dilation) to remove
     * small noise artifacts like drill-hole dots.
     *
     * <p>How it works: erosion shrinks all dark regions by {@code radius} pixels,
     * which eliminates dots smaller than the kernel. Dilation then restores
     * the surviving text characters to their original size.</p>
     *
     * @param image  binary/grayscale image
     * @param radius kernel radius (1 = 3x3, 2 = 5x5, etc.)
     * @return image with small dark artifacts removed
     */
    public static BufferedImage morphologicalOpen(BufferedImage image, int radius) {
        if (image == null) return null;

        int width = image.getWidth();
        int height = image.getHeight();
        int kernelSize = radius * 2 + 1;

        LOGGER.fine("Morphological open: kernel " + kernelSize + "x" + kernelSize);

        // Erosion: min-filter (dark expands → small dark dots survive only if they're big)
        BufferedImage eroded = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int maxVal = 0; // We want to REMOVE small dark spots → use max filter for erosion on inverted logic
                // For text (black on white): erosion = max filter (shrinks dark areas)
                int localMax = 0;
                for (int ky = -radius; ky <= radius; ky++) {
                    for (int kx = -radius; kx <= radius; kx++) {
                        int px = Math.max(0, Math.min(width - 1, x + kx));
                        int py = Math.max(0, Math.min(height - 1, y + ky));
                        int val = image.getRGB(px, py) & 0xFF;
                        localMax = Math.max(localMax, val);
                    }
                }
                int rgb = (localMax << 16) | (localMax << 8) | localMax;
                eroded.setRGB(x, y, rgb | 0xFF000000);
            }
        }

        // Dilation: min-filter (restores surviving dark regions)
        BufferedImage dilated = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int localMin = 255;
                for (int ky = -radius; ky <= radius; ky++) {
                    for (int kx = -radius; kx <= radius; kx++) {
                        int px = Math.max(0, Math.min(width - 1, x + kx));
                        int py = Math.max(0, Math.min(height - 1, y + ky));
                        int val = eroded.getRGB(px, py) & 0xFF;
                        localMin = Math.min(localMin, val);
                    }
                }
                int rgb = (localMin << 16) | (localMin << 8) | localMin;
                dilated.setRGB(x, y, rgb | 0xFF000000);
            }
        }

        return dilated;
    }

    // ── NEW: Line Removal ─────────────────────────────────────────────

    /**
     * Remove long, thin horizontal and vertical lines from the image.
     * These are typically circuit traces, table borders, or drawing geometry
     * that Tesseract misreads as L, I, 1, |.
     *
     * <p>Uses a run-length approach: scans each row/column for continuous runs
     * of dark pixels. If a run exceeds {@code minLength} and is ≤ 3px thick,
     * it's painted white.</p>
     *
     * @param image     binary/grayscale image
     * @param minLength minimum run length (in pixels) to consider as a "line"
     * @return image with long thin lines masked out
     */
    public static BufferedImage removeLines(BufferedImage image, int minLength) {
        if (image == null) return null;

        int width = image.getWidth();
        int height = image.getHeight();
        int darkThreshold = 128;

        // Work on a copy
        BufferedImage result = copyImage(image);

        // Horizontal line removal: scan each row
        for (int y = 0; y < height; y++) {
            int runStart = -1;
            for (int x = 0; x <= width; x++) {
                boolean isDark = (x < width) && ((result.getRGB(x, y) & 0xFF) < darkThreshold);
                if (isDark) {
                    if (runStart < 0) runStart = x;
                } else {
                    if (runStart >= 0) {
                        int runLen = x - runStart;
                        if (runLen >= minLength && isLineThin(result, runStart, x, y, true, 3, darkThreshold)) {
                            // Paint this run white
                            for (int px = runStart; px < x; px++) {
                                result.setRGB(px, y, 0xFFFFFFFF);
                            }
                        }
                        runStart = -1;
                    }
                }
            }
        }

        // Vertical line removal: scan each column
        for (int x = 0; x < width; x++) {
            int runStart = -1;
            for (int y = 0; y <= height; y++) {
                boolean isDark = (y < height) && ((result.getRGB(x, y) & 0xFF) < darkThreshold);
                if (isDark) {
                    if (runStart < 0) runStart = y;
                } else {
                    if (runStart >= 0) {
                        int runLen = y - runStart;
                        if (runLen >= minLength && isLineThin(result, runStart, y, x, false, 3, darkThreshold)) {
                            // Paint this run white
                            for (int py = runStart; py < y; py++) {
                                result.setRGB(x, py, 0xFFFFFFFF);
                            }
                        }
                        runStart = -1;
                    }
                }
            }
        }

        LOGGER.fine("Line removal complete (min length: " + minLength + "px)");
        return result;
    }

    /**
     * Check if a run of dark pixels is "thin" (≤ maxThicknessPx in the perpendicular direction).
     * This prevents erasing thick text blobs that happen to span the minLength threshold.
     */
    private static boolean isLineThin(BufferedImage img, int runStart, int runEnd,
                                       int fixedCoord, boolean horizontal,
                                       int maxThickness, int darkThreshold) {
        int width = img.getWidth();
        int height = img.getHeight();

        // Sample a few points along the run and check perpendicular thickness
        int sampleCount = Math.min(5, runEnd - runStart);
        int step = Math.max(1, (runEnd - runStart) / sampleCount);

        for (int i = runStart; i < runEnd; i += step) {
            int thickness = 0;
            for (int d = -maxThickness; d <= maxThickness; d++) {
                int px, py;
                if (horizontal) {
                    px = i;
                    py = fixedCoord + d;
                } else {
                    px = fixedCoord + d;
                    py = i;
                }
                if (px >= 0 && px < width && py >= 0 && py < height) {
                    if ((img.getRGB(px, py) & 0xFF) < darkThreshold) {
                        thickness++;
                    }
                }
            }
            if (thickness > maxThickness) {
                return false; // Too thick at this sample point → probably text, not a line
            }
        }
        return true;
    }

    // ── NEW: Small Component Removal ──────────────────────────────────

    /**
     * Remove small connected components (dark blobs) smaller than
     * {@code minArea} pixels. This cleans up tick marks, stray dots,
     * and border debris that survived other preprocessing.
     *
     * <p>Uses a simple flood-fill labeling on binarized pixels.</p>
     *
     * @param image   binary/grayscale image
     * @param minArea minimum dark-pixel area to keep (components smaller than this are erased)
     * @return cleaned image
     */
    public static BufferedImage removeSmallComponents(BufferedImage image, int minArea) {
        if (image == null) return null;

        int width = image.getWidth();
        int height = image.getHeight();
        int darkThreshold = 128;

        BufferedImage result = copyImage(image);
        boolean[][] visited = new boolean[height][width];

        int removedCount = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!visited[y][x] && (result.getRGB(x, y) & 0xFF) < darkThreshold) {
                    // Flood fill to find the connected component
                    java.util.List<int[]> component = new java.util.ArrayList<>();
                    java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
                    queue.add(new int[]{x, y});
                    visited[y][x] = true;

                    while (!queue.isEmpty()) {
                        int[] p = queue.poll();
                        component.add(p);

                        // 4-connected neighbors
                        int[][] neighbors = {{p[0]-1, p[1]}, {p[0]+1, p[1]},
                                             {p[0], p[1]-1}, {p[0], p[1]+1}};
                        for (int[] n : neighbors) {
                            if (n[0] >= 0 && n[0] < width && n[1] >= 0 && n[1] < height
                                    && !visited[n[1]][n[0]]
                                    && (result.getRGB(n[0], n[1]) & 0xFF) < darkThreshold) {
                                visited[n[1]][n[0]] = true;
                                queue.add(n);
                            }
                        }

                        // Cap component size to avoid excessive memory
                        if (component.size() > minArea * 2) {
                            break; // Already big enough to keep
                        }
                    }

                    // If the component is small, erase it
                    if (component.size() < minArea) {
                        for (int[] p : component) {
                            result.setRGB(p[0], p[1], 0xFFFFFFFF);
                        }
                        removedCount++;
                    }
                }
            }
        }

        if (removedCount > 0) {
            LOGGER.fine("Removed " + removedCount + " small components (< " + minArea + "px)");
        }
        return result;
    }

    // ── Utility Methods ───────────────────────────────────────────────

    /**
     * Check if image has low contrast or faint text.
     * This indicates a scanned document that would benefit from thresholding.
     */
    private static boolean isLowContrast(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // Sample a grid of pixels for performance
        int step = Math.max(1, Math.min(width, height) / 100);
        int[] histogram = new int[256];
        int sampleCount = 0;

        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                int pixel = image.getRGB(x, y) & 0xFF;
                histogram[pixel]++;
                sampleCount++;
            }
        }

        // Find 5th and 95th percentiles to ignore outliers
        int p05 = 0, p95 = 255;
        int count = 0;
        for (int i = 0; i < 256; i++) {
            count += histogram[i];
            if (count > sampleCount * 0.05) {
                p05 = i;
                break;
            }
        }
        
        count = 0;
        for (int i = 255; i >= 0; i--) {
            count += histogram[i];
            if (count > sampleCount * 0.05) {
                p95 = i;
                break;
            }
        }

        int range = p95 - p05;
        // If the main body of pixels is compressed into less than 150 intensity levels,
        // or if the darkest main pixel is > 80 (meaning there is no true black text),
        // we consider it low contrast / faint text.
        return range < 150 || p05 > 80;
    }

    /** Create a deep copy of a BufferedImage. */
    private static BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), source.getType());
        Graphics2D g = copy.createGraphics();
        try {
            g.drawImage(source, 0, 0, null);
        } finally {
            g.dispose();
        }
        return copy;
    }
}
