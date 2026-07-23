package com.ocr.matching;

import com.ocr.models.ExtractionMatch;

import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Detects checkmarks (tick/V marks) near labels and determines their association
 * with list options.
 *
 * <p>Design rationale for this PDF format:
 * <ul>
 *   <li>✅ (tick/checkmark) → OCR renders as 'V' or '✓' → means TICKED/SELECTED</li>
 *   <li>❎ (cross/X mark)   → OCR renders as 'X'         → means UNTICKED/NOT SELECTED</li>
 * </ul>
 * Therefore only V-style tick marks are treated as "checked".
 * X marks are intentionally excluded — they represent the wrong/unticked state.
 * Any mark (tick OR cross) that OCR sees inside a box is treated as the box having
 * content, but only a tick (V) means the option is selected.
 * </p>
 *
 * This implementation is useful for checkbox-style PDFs.
 */
public class CheckboxDetector {
    private static final Logger LOGGER = Logger.getLogger(CheckboxDetector.class.getName());

    /**
     * Determines the ticked checkbox option for a given text and options list.
     *
     * <p>Only V/tick-style marks count as "checked". X marks are excluded because
     * in the target PDF format, ❎ (X) means unticked and ✅ (tick) means ticked.
     * The rule is: if ANY mark is inside a checkbox it is considered marked,
     * but only a TICK mark (V) indicates that option is selected.</p>
     */
    public static ExtractionMatch detectCheckedOption(String line, java.util.List<String> options) {
        if (line == null || line.isBlank() || options == null || options.isEmpty()) {
            return null;
        }

        LOGGER.fine("Evaluating checkbox line: " + line);

        // ── Pre-process: map non-ASCII / special tick characters to 'V' ────────
        // PDFs (especially scanned/OCR'd ones) render checked checkboxes as a
        // variety of symbols.  We normalise them all to 'V' before analysis so
        // that the standard tick-detection logic below handles them uniformly.
        //
        // Known tick symbols seen in the wild:
        //   ý  (U+00FD) Latin small letter y with acute — very common in Tesseract output
        //   ÿ  (U+00FF) Latin small letter y with diaeresis
        //   √  (U+221A) Square root / mathematical check
        //   ✓  (U+2713) Check mark
        //   ✔  (U+2714) Heavy check mark
        //   •  (U+2022) Bullet — sometimes used as a filled checkbox
        //   ¥  (U+00A5) Yen sign — another common Tesseract misread of a tick box
        //   ¢  (U+00A2) Cent sign — less common but seen
        String normalizedLine = line
            .replace('\u00FD', 'V')  // ý → V
            .replace('\u00FF', 'V')  // ÿ → V
            .replace('\u221A', 'V')  // √ → V
            .replace('\u2713', 'V')  // ✓ → V
            .replace('\u2714', 'V')  // ✔ → V
            .replace('\u2022', 'V')  // • → V (bullet as checked box)
            .replace('\u00A5', 'V')  // ¥ → V
            .replace('\u00A2', 'V'); // ¢ → V

        // Normalize text for easier matching but preserve spacing for proximity.
        // Strip everything except alphanumeric, whitespace, and bracket/punctuation chars.
        String upperLine = normalizedLine.toUpperCase().replaceAll("[^A-Z0-9\\s+\\-/*:.(),\\[\\]]", " ");

        int bestScore = Integer.MAX_VALUE;
        String bestOption = "";
        int bestCheckIdx = -1;
        int bestCheckLen = 1;

        // ── Tick-mark detection (ONLY V, not X) ────────────────────────────
        // We deliberately exclude 'X' here because:
        //   ✅ → OCR → 'V'  = ticked/selected
        //   ❎ → OCR → 'X'  = unticked/not selected
        // Including X caused every checkbox (ticked OR unticked) to be selected.
        java.util.List<Integer> checkedIndices = new java.util.ArrayList<>();
        java.util.List<Integer> checkedLengths = new java.util.ArrayList<>();

        // Standalone 'V' (tick) not surrounded by other letters.
        // Also exclude 'V' immediately followed by a hyphen (e.g. "V-SCORING") —
        // that's the option label text itself, not a tick mark.
        Pattern tickPattern = Pattern.compile("(?<![A-Z0-9])V(?![A-Z0-9\\-])");
        Matcher tickMatcher = tickPattern.matcher(upperLine);
        while (tickMatcher.find()) {
            checkedIndices.add(tickMatcher.start());
            checkedLengths.add(1);
        }

        // Bracketed tick marks: [V], [v], [*], [✓] — but NOT [X]
        Pattern boxTickPattern = Pattern.compile("\\[\\s*[V*]\\s*\\]");
        Matcher boxTickMatcher = boxTickPattern.matcher(upperLine);
        while (boxTickMatcher.find()) {
            checkedIndices.add(boxTickMatcher.start());
            checkedLengths.add(boxTickMatcher.end() - boxTickMatcher.start());
        }

        if (checkedIndices.isEmpty()) {
            return null; // No tick marks found — nothing is checked
        }

        // Build a set of character ranges occupied by ALL option texts on this line.
        // Any 'V' tick that falls inside an option's own text is NOT a tick mark —
        // it's part of the label (e.g. the 'V' in "V-SCORING" or "VIA FILL").
        java.util.List<int[]> optionRanges = new java.util.ArrayList<>();
        for (String opt : options) {
            if (opt == null || opt.isBlank()) continue;
            String upperOpt = opt.toUpperCase().trim();
            int idx = 0;
            while ((idx = upperLine.indexOf(upperOpt, idx)) >= 0) {
                optionRanges.add(new int[]{idx, idx + upperOpt.length()});
                idx += upperOpt.length();
            }
        }

        // Filter: remove tick positions that fall inside any option text range
        java.util.List<Integer> filteredIndices = new java.util.ArrayList<>();
        java.util.List<Integer> filteredLengths = new java.util.ArrayList<>();
        for (int i = 0; i < checkedIndices.size(); i++) {
            int ci = checkedIndices.get(i);
            boolean insideOption = false;
            for (int[] range : optionRanges) {
                if (ci >= range[0] && ci < range[1]) {
                    insideOption = true;
                    break;
                }
            }
            if (!insideOption) {
                filteredIndices.add(ci);
                filteredLengths.add(checkedLengths.get(i));
            }
        }

        if (filteredIndices.isEmpty()) {
            return null; // Only Vs found were inside option labels — not real tick marks
        }

        // Evaluate proximity of each option to the nearest valid tick mark
        for (String option : options) {
            if (option == null || option.isBlank()) continue;

            String upperOption = option.toUpperCase().trim();
            int optionIdx = upperLine.indexOf(upperOption);

            if (optionIdx >= 0) {
                for (int i = 0; i < filteredIndices.size(); i++) {
                    int checkIdx = filteredIndices.get(i);
                    int len = filteredLengths.get(i);
                    int dist = Math.abs(checkIdx - optionIdx);
                    // Slight penalty if tick is after the option label
                    if (checkIdx > optionIdx) {
                        dist += 2;
                    }
                    if (dist < bestScore && dist < 30) { // Must be reasonably close (widened for long labels)
                        bestScore = dist;
                        bestOption = option;
                        bestCheckIdx = checkIdx;
                        bestCheckLen = len;
                    }
                }
            }
        }

        if (!bestOption.isEmpty()) {
            LOGGER.info("Detected ticked checkbox for option: '" + bestOption + "' (distance: " + bestScore + ")");
            return new ExtractionMatch(bestOption, bestCheckIdx, bestCheckIdx + bestCheckLen);
        }

        return null;
    }
}
