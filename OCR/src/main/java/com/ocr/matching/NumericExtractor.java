package com.ocr.matching;

import com.ocr.models.ExtractionMatch;

import java.util.Locale;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts numeric values from text near anchor keywords.
 *
 * <p>Designed for PCB specifications where numeric values appear near labels:
 * <ul>
 *   <li>"PCB Thickness: 1.6mm"</li>
 *   <li>"Board Thickness = 1.6 MM"</li>
 *   <li>"Finished Board Thickness (1.6MM)"</li>
 * </ul>
 * </p>
 *
 * <p>Also handles common OCR misreads of digits:
 * {@code l.6} → {@code 1.6}, {@code O.8} → {@code 0.8}.</p>
 */
public class NumericExtractor {
    private static final Logger LOGGER = Logger.getLogger(NumericExtractor.class.getName());

    /**
     * Search for a numeric value near an anchor keyword.
     *
     * @param text    full document text
     * @param anchors one or more anchor keywords to search near (e.g., "THICKNESS", "BOARD THICKNESS")
     * @return the extracted numeric value as an ExtractionMatch, or null if not found
     */
    public static ExtractionMatch extractNearAnchor(String text, String... anchors) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        // Phase 0.5a: CIRCLED MARKER (image-scan based — beats all text heuristics)
        // The CircleDetector in TesseractExtractor runs oval perimeter pixel analysis on the
        // raw page image and injects a ---CIRCLED:xxx--- tag when it finds a drawn circle
        // around a thickness candidate.  When present, this is more reliable than any
        // text-based heuristic.
        {
            java.util.regex.Pattern circleMarker = java.util.regex.Pattern.compile(
                "---CIRCLED:(t?[0-9]+(?:[.,][0-9]+)?)---",
                java.util.regex.Pattern.CASE_INSENSITIVE
            );
            java.util.regex.Matcher cm = circleMarker.matcher(text);
            if (cm.find()) {
                String raw = cm.group(1).trim().replace(',', '.');
                String value = normalizeNumber(raw);
                if (isValidThickness(value)) {
                    LOGGER.info("Numeric extraction (circle-detector marker): '" + value + "'");
                    return new ExtractionMatch(value, cm.start(1), cm.end(1));
                }
            }
        }

        // Phase 0.5b: JAPANESE CIRCLED/PARENTHESIZED FORMAT
        // Japanese PCB spec sheets (e.g. Shindegen) indicate the selected value by drawing a
        // circle around it: "t1.0  t1.2  (t1.6)  t2.0"
        // OCR sometimes renders the circle as parentheses → extract the parenthesized value.
        // Pattern: near the anchor, find a value explicitly wrapped in ( ) with optional
        // 't' prefix (e.g. "(t1.6)") and optional mm suffix.
        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;
            String flexAnchor0 = java.util.Arrays.stream(anchor.trim().split("\\s+"))
                    .map(Pattern::quote)
                    .collect(java.util.stream.Collectors.joining("\\s+"));
            // Look within 300 chars of the anchor for a parenthesized number
            Pattern paren = Pattern.compile(
                "(?is)" + flexAnchor0 + ".{0,300}?\\(\\s*t?\\s*([0-9]+(?:[.,][0-9]+)?)\\s*(?:mm|MM)?\\s*\\)",
                Pattern.CASE_INSENSITIVE
            );
            Matcher pm = paren.matcher(text);
            if (pm.find()) {
                String raw = pm.group(1).trim().replace(',', '.');
                String value = normalizeNumber(raw);
                if (isValidThickness(value)) {
                    LOGGER.info("Numeric extraction (Japanese circled format): '" + value + "' near '" + anchor + "'");
                    return new ExtractionMatch(value, pm.start(1), pm.end(1));
                }
            }
        }

        // Phase 1: Try strict adjacency match for all anchors first (highest confidence).

        // This handles the common "Final PCB thickness: 1.6mm" label+value pattern and
        // must run BEFORE Phase 0 so that a clear label next to the value always wins.
        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;

            ExtractionMatch result = tryStrictExtractNear(text, anchor);
            if (result != null) {
                LOGGER.info("Numeric extraction (strict-adjacency): '" + result.getValue() + "' near '" + anchor + "'");
                return result;
            }
        }

        // Phase 0.75: DOCSTRUM LINE-AWARE SEARCH
        // When Docstrum markers (---DOCLINE:---) are present, search for the anchor WITHIN
        // a Docstrum line and then look for a numeric value in that SAME line or the
        // immediately adjacent lines (within ±1 line index).
        // This is more precise than the 30-char semi-strict window because Docstrum lines
        // reflect actual printed text lines, not arbitrary character distances.
        //
        // Typical PCB layout this helps with:
        //   Line N:   "THICKNESS OF PRINT CIRCUIT BOARD"  ← anchor line
        //   Line N+1: "t1.0  t1.2  t1.6  t2.0"           ← value on NEXT line
        {
            ExtractionMatch docResult = tryDocstrumLineSearch(text, anchors);
            if (docResult != null) {
                LOGGER.info("Numeric extraction (docstrum-line): '" + docResult.getValue() + "'");
                return docResult;
            }
        }

        // Phase 1.5: Try range match (e.g. 1.44 to 1.70) to take the average
        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;
            ExtractionMatch result = tryRangeExtractNear(text, anchor);
            if (result != null) {
                LOGGER.info("Numeric extraction (range-average): '" + result.getValue() + "' near '" + anchor + "'");
                return result;
            }
        }

        // Phase 0 (fallback): RAW MATERIAL GE comma-delimited pattern.
        // e.g. "* RAW MATERIAL GE ,1.6," in stackup tables that have no clear label.
        // This runs AFTER strict anchor matching so it never overrides a clean label+value.
        ExtractionMatch rawMatMatch = tryRawMaterialGeExtract(text);
        if (rawMatMatch != null) {
            LOGGER.info("Numeric extraction (RAW MATERIAL GE fallback): '" + rawMatMatch.getValue() + "'");
            return rawMatMatch;
        }

        // Phase 2: Try loose window match for all anchors as a last fallback
        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;

            ExtractionMatch result = tryLooseExtractNear(text, anchor);
            if (result != null) {
                LOGGER.info("Numeric extraction (loose-window): '" + result.getValue() + "' near '" + anchor + "'");
                return result;
            }
        }

        return null;
    }

    // ────────────────────────────────────────────────────────────────────────────
    // Priority 2b — Tolerance-aware extraction
    // ────────────────────────────────────────────────────────────────────────────

    /**
     * Like {@link #extractNearAnchor} but also captures any ±tolerance suffix
     * (e.g. {@code "1.6 ± 10%"} → nominal="1.6", tolerance="10", type=PERCENT).
     *
     * <p>The method runs the same anchor-search pipeline and then, on the raw
     * matched text, looks for a tolerance pattern BEFORE the nominal normaliser
     * strips it away.</p>
     *
     * @param text    full document text
     * @param anchors anchor keywords (same as {@link #extractNearAnchor})
     * @return a {@link com.ocr.models.ToleranceResult} with nominal + optional tolerance,
     *         or {@code null} if no numeric value was found
     */
    public static com.ocr.models.ToleranceResult extractWithTolerance(String text, String... anchors) {
        if (text == null || text.isEmpty()) return null;

        // Regex that captures: optional 't' prefix, a number, optional unit,
        // then an optional tolerance suffix.
        //   Group 1 = nominal digits (may include 't', OCR artifacts)
        //   Group 2 = unit (mm) if present before tolerance
        //   Group 3 = tolerance digits (after ±, +/-, ±)
        //   Group 4 = tolerance unit (% or mm or nothing)
        Pattern tolPattern = Pattern.compile(
            "(?i)" +
            "t?([lLoO0-9]+(?:[.,][lLoO0-9]+)?)" +     // G1: nominal
            "\\s*(?:(mm)\\s*)?" +                       // G2: optional mm
            "(?:" +
            "  (?:[\\u00B1]|[+][/\\-]|[+\\-])\\s*" +  // ± sign
            "  ([0-9]+(?:[.,][0-9]+)?)" +               // G3: tolerance value
            "  \\s*([%]|mm)?" +                         // G4: tolerance unit
            ")?",
            Pattern.COMMENTS
        );

        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;

            String flexAnchor = java.util.Arrays.stream(anchor.trim().split("\\s+"))
                    .map(Pattern::quote)
                    .collect(java.util.stream.Collectors.joining("\\s+"));

            // Find anchor in text, then scan up to 60 chars after it
            Pattern anchorPat = Pattern.compile("(?is)" + flexAnchor);
            java.util.regex.Matcher anchorMatcher = anchorPat.matcher(text);
            while (anchorMatcher.find()) {
                int scanStart = anchorMatcher.end();
                int scanEnd   = Math.min(scanStart + 80, text.length());
                String region = text.substring(scanStart, scanEnd);

                java.util.regex.Matcher m = tolPattern.matcher(region);
                while (m.find()) {
                    String rawNominal  = m.group(1);
                    String unitStr     = m.group(2);         // may be null
                    String rawTol      = m.group(3);         // may be null
                    String tolUnitStr  = m.group(4);         // may be null

                    String nominal = normalizeNumber(rawNominal);
                    if (!isValidThickness(nominal)) continue;

                    // Determine tolerance
                    String toleranceVal  = null;
                    com.ocr.models.ToleranceResult.ToleranceType tolType = null;
                    if (rawTol != null && !rawTol.isBlank()) {
                        toleranceVal = normalizeNumber(rawTol);
                        if ("%".equals(tolUnitStr)) {
                            tolType = com.ocr.models.ToleranceResult.ToleranceType.PERCENT;
                        } else {
                            // absolute mm tolerance
                            tolType = com.ocr.models.ToleranceResult.ToleranceType.ABSOLUTE;
                            if (tolUnitStr == null) unitStr = (unitStr != null) ? unitStr : null;
                        }
                    }

                    int absStart = scanStart + m.start(1);
                    int absEnd   = scanStart + m.end(1);
                    String unit  = unitStr != null ? unitStr : (tolUnitStr != null && !"%".equals(tolUnitStr) ? tolUnitStr : null);

                    LOGGER.info("Tolerance extraction: nominal='" + nominal + "'"
                            + (toleranceVal != null ? ", tol=±" + toleranceVal + (tolType == com.ocr.models.ToleranceResult.ToleranceType.PERCENT ? "%" : " mm") : "")
                            + " near '" + anchor + "'");

                    return new com.ocr.models.ToleranceResult(nominal, toleranceVal, tolType, unit, absStart, absEnd);
                }
            }
        }
        return null;
    }


    /**
     * Extract a numeric value from a specific line of text.
     * Useful when the line has already been identified as containing the target field.
     */
    public static ExtractionMatch extractFromLine(String line) {

        if (line == null || line.isBlank()) {
            return null;
        }

        // Pattern: number followed by mm/MM
        Matcher mmMatcher = Pattern.compile(
                "([0-9]+(?:[.,][0-9]+)?)\\s*(?:mm|MM)\\b"
        ).matcher(line);
        if (mmMatcher.find()) {
            return new ExtractionMatch(normalizeNumber(mmMatcher.group(1)), mmMatcher.start(1), mmMatcher.end(1));
        }

        // Pattern: number in parentheses (common in spec sheets)
        Matcher parenMatcher = Pattern.compile(
                "\\(([0-9]+(?:[.,][0-9]+)?)\\s*(?:mm|MM)?\\)"
        ).matcher(line);
        if (parenMatcher.find()) {
            return new ExtractionMatch(normalizeNumber(parenMatcher.group(1)), parenMatcher.start(1), parenMatcher.end(1));
        }

        // Pattern: standalone decimal number after colon/equals
        Matcher colonMatcher = Pattern.compile(
                "[:=]\\s*([0-9]+(?:[.,][0-9]+)?)"
        ).matcher(line);
        if (colonMatcher.find()) {
            return new ExtractionMatch(normalizeNumber(colonMatcher.group(1)), colonMatcher.start(1), colonMatcher.end(1));
        }

        return null;
    }

    // ── Internal ────────────────────────────────────────────────────────

    /**
     * Phase 0.75: Docstrum line-aware thickness search.
     *
     * <p>Parses {@code ---DOCLINE:...---} markers injected by
     * {@code TesseractExtractor} after Docstrum layout analysis.
     * Finds the Docstrum line(s) containing any of the {@code anchors},
     * then searches that line AND the immediately adjacent lines (±1) for a
     * valid thickness value.
     *
     * <p>This is more precise than the 30-char semi-strict window because
     * Docstrum lines map to actual printed text lines — the search is
     * bounded by real layout, not an arbitrary character count.
     *
     * @return an ExtractionMatch if a thickness is found in a Docstrum-adjacent line, else null
     */
    private static ExtractionMatch tryDocstrumLineSearch(String text, String... anchors) {
        // Extract all DOCLINE texts in order
        Pattern docLinePattern = Pattern.compile(
            "---DOCLINE:(.*?)---", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        java.util.List<String> docLines = new java.util.ArrayList<>();

        Matcher dlm = docLinePattern.matcher(text);
        while (dlm.find()) {
            String lineText = dlm.group(1).trim();
            if (!lineText.isEmpty()) docLines.add(lineText);
        }

        if (docLines.isEmpty()) {
            // ── PDFBox fast-path fallback ──
            // No Docstrum markers present — the text came from PDFBox which already
            // preserves line breaks with \n.  Split by newline and treat each line as a
            // Docstrum line.  This gives the same anchor→adjacent-line search benefit
            // without requiring image analysis.
            String[] rawLines = text.split("\\n");
            for (String line : rawLines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) docLines.add(trimmed);
            }
        }

        if (docLines.isEmpty()) return null;

        // For each anchor, find the Docstrum line(s) that contain it
        Pattern numPat = Pattern.compile(
            "(?<![A-Za-z\\d])t?([lLoO0-9Ff]+(?:[.,][lLoO0-9Ff]+)?)(?:\\s*(?:mm|MM)|\\s|$)",
            Pattern.CASE_INSENSITIVE);

        for (String anchor : anchors) {
            if (anchor == null || anchor.isBlank()) continue;
            String anchorUpper = anchor.trim().toUpperCase();

            for (int li = 0; li < docLines.size(); li++) {
                if (!docLines.get(li).toUpperCase().contains(anchorUpper)) continue;

                // Search the anchor line itself AND up to 2 adjacent lines for a thickness value
                int fromLine = Math.max(0, li);
                int toLine   = Math.min(docLines.size() - 1, li + 2);  // anchor + next 2 lines

                for (int si = fromLine; si <= toLine; si++) {
                    String searchLine = docLines.get(si);
                    Matcher nm = numPat.matcher(searchLine);

                    // Collect all valid thickness candidates in this line
                    java.util.List<String> candidates = new java.util.ArrayList<>();
                    while (nm.find()) {
                        String raw = nm.group(1);
                        String val = normalizeNumber(raw);
                        if (isValidThickness(val)) candidates.add(val);
                    }

                    if (!candidates.isEmpty()) {
                        // Multiple candidates on same line (e.g. "t1.0 t1.2 t1.6 t2.0"):
                        // Prefer the one closest to the standard 1.6mm default, unless
                        // a CIRCLED marker already resolved the ambiguity (Phase 0.5a).
                        // For now, take the LAST candidate (right-most on the line).
                        // Phase 0.5a (circle detection) runs first so this path is only
                        // reached when there is no circle information.
                        String chosen = candidates.get(candidates.size() - 1);
                        // Actually prefer the most common PCB thickness if among candidates
                        for (String preferred : new String[]{"1.6", "1.0", "0.8", "1.2", "2.0"}) {
                            if (candidates.contains(preferred)) { chosen = preferred; break; }
                        }
                        // Find position of chosen value in original text for start/end indices
                        int idx = text.indexOf(chosen);
                        int start = idx >= 0 ? idx : -1;
                        int end   = start >= 0 ? start + chosen.length() : -1;
                        LOGGER.info("Docstrum line search: anchor='" + anchor
                                + "' line=" + li + " → candidate='" + chosen + "'"
                                + (candidates.size() > 1 ? " (from " + candidates + ")" : ""));
                        return new ExtractionMatch(chosen, start, end);
                    }
                }
            }
        }

        return null;
    }

    /**
     * Handles the pattern:  * RAW MATERIAL GE ,1.6,
     * The thickness is the first numeric token after a comma following the anchor phrase.
     *
     * <p>Guard: rejects values that are immediately preceded by "FR" (e.g. "FR4.0" is
     * the base material grade, NOT the board thickness).</p>
     */
    private static ExtractionMatch tryRawMaterialGeExtract(String text) {
        // Matches "RAW MATERIAL GE" (with optional spaces/special chars) then ",<number>"
        Pattern p = Pattern.compile(
            "RAW\\s+MATERIAL\\s+GE[^,\\n]{0,30},\\s*([0-9]+(?:[.,][0-9]+)?)",
            Pattern.CASE_INSENSITIVE
        );
        Matcher m = p.matcher(text);
        if (m.find()) {
            String raw = m.group(1).trim().replace(',', '.');
            // Guard: if the 2 characters directly before the digit are "FR" (case-insensitive)
            // the token is a base-material grade like "FR4" or "FR4.0", not a thickness.
            int numStart = m.start(1);
            if (numStart >= 2) {
                String prefix = text.substring(numStart - 2, numStart).toUpperCase();
                if (prefix.endsWith("FR") || prefix.endsWith("R4")) {
                    LOGGER.info("Numeric extraction (RAW MATERIAL GE): skipping '" + raw
                            + "' — looks like a base material grade (prefix='" + prefix + "')");
                    return null;
                }
            }
            if (isValidThickness(raw)) {
                return new ExtractionMatch(raw, m.start(1), m.end(1));
            }
        }
        return null;
    }

    private static ExtractionMatch tryStrictExtractNear(String text, String anchor) {
        String flexAnchor = java.util.Arrays.stream(anchor.trim().split("\\s+"))
                .map(Pattern::quote)
                .collect(java.util.stream.Collectors.joining("\\s+"));

        // ── Phase 1: STRICT ADJACENCY (Highest Confidence) ──
        // Value comes immediately after the anchor (with optional colon/equals/spaces)
        // Unit is optional because the label might literally say "Thickness (mm)".
        Pattern[] strictPatterns = {
            // "PCB Thickness: 1.6mm", "Thickness (mm) 1.57", or "Thickness=1.6"
            // (?<![A-Za-z\d]) prevents matching a digit-tail inside a code like GV2, CU-OBD2, L1...
            Pattern.compile("(?is)" + flexAnchor + "\\s*(?:\\(mm\\)|\\(MM\\))?\\s*[:=\\-|]?\\s*"
                    + "(?<![A-Za-z\\d])t?([lLoO0-9Ff]+(?:[.,\\s][lLoO0-9Ff]+)?)(?:\\s*(?:mm|MM|%|\\+|-|\u00b1)\\b|\\s*(?:%|\\+|-|\u00b1)|\\s|$|\\))"),

            // "Finished Board Thickness (1.6MM)" or "(1.6)" immediately following
            Pattern.compile("(?is)" + flexAnchor + "\\s*\\((?<![A-Za-z\\d])t?([lLoO0-9Ff]+(?:[.,\\s][lLoO0-9Ff]+)?)\\s*(?:mm|MM|%|\\+|-|\u00b1)?\\)"),

            // Number BEFORE anchor with unit (e.g. "1.6mm Board Thickness")
            Pattern.compile("(?is)(?<![A-Za-z\\d])t?([lLoO0-9Ff]+(?:[.,\\s][lLoO0-9Ff]+)?)\\s*(?:mm|MM)\\s+(?:[A-Za-z]+\\s+)?" + flexAnchor)
        };

        for (Pattern pattern : strictPatterns) {
            Matcher matcher = pattern.matcher(text);
            while (matcher.find()) {
                String raw = matcher.group(1);
                String value = normalizeNumber(raw);
                if (isValidThickness(value)) {
                    return new ExtractionMatch(value, matcher.start(1), matcher.end(1));
                }
            }
        }

        // ── Phase 1b: SEMI-STRICT (allows up to 30 chars of OCR noise between anchor and number) ──
        // Catches: "MATERIAL!ligh TG 1.6" where OCR inserts garbage between label and value
        // (?<![A-Za-z\d]) prevents matching digit-tails inside codes (GV2 → '2', L1 → '1').
        // t? explicitly allows the Japanese 't' thickness prefix (t1.6 → 1.6).
        Pattern semiStrict = Pattern.compile("(?is)" + flexAnchor + ".{0,30}?"
                + "(?<![A-Za-z\\d])t?([lLoO0-9Ff]+(?:[.,\\s][lLoO0-9Ff]+)?)(?:\\s*(?:mm|MM|%|\\+|-|\u00b1)\\b|\\s*(?:%|\\+|-|\u00b1)|\\s|$|\\))");
        Matcher semiMatcher = semiStrict.matcher(text);
        while (semiMatcher.find()) {
            // Guard: skip if the text between anchor and number contains "DIELECTRIC" / "CONSTANT" 
            String gapText = text.substring(semiMatcher.start(), semiMatcher.start(1)).toUpperCase();
            if (!gapText.contains("DIELECTRIC") && !gapText.contains("CONSTANT") && !gapText.contains("DK")) {
                String raw = semiMatcher.group(1);
                String value = normalizeNumber(raw);
                if (isValidThickness(value)) {
                    LOGGER.info("Numeric extraction (semi-strict): '" + value + "' near '" + anchor + "'");
                    return new ExtractionMatch(value, semiMatcher.start(1), semiMatcher.end(1));
                }
            }
        }
        
        return null;
    }

    private static ExtractionMatch tryRangeExtractNear(String text, String anchor) {
        String flexAnchor = java.util.Arrays.stream(anchor.trim().split("\\s+"))
                .map(java.util.regex.Pattern::quote)
                .collect(java.util.stream.Collectors.joining("\\s+"));

        java.util.regex.Pattern[] rangePatterns = {
            // Forward: "PCB THICKNESS 1.44 TO 1.70"
            java.util.regex.Pattern.compile("(?is)" + flexAnchor + ".{0,150}?"
                    + "([lLoO0-9Ff]+(?:[.,][lLoO0-9Ff]+)?)\\s*(?:mm|MM|mils?)?\\s*(?:\\bTO\\b|\\bto\\b|-|~)\\s*([lLoO0-9Ff]+(?:[.,][lLoO0-9Ff]+)?)\\s*(?:mm|MM|mils?|%|\\+|-|±)?\\b"),
            // Backward: "1.44 TO 1.70 PCB THICKNESS"
            java.util.regex.Pattern.compile("(?is)([lLoO0-9Ff]+(?:[.,][lLoO0-9Ff]+)?)\\s*(?:mm|MM|mils?)?\\s*(?:\\bTO\\b|\\bto\\b|-|~)\\s*([lLoO0-9Ff]+(?:[.,][lLoO0-9Ff]+)?)\\s*(?:mm|MM|mils?)?\\s+(?:[A-Za-z]+\\s+){0,3}" + flexAnchor)
        };

        for (java.util.regex.Pattern pattern : rangePatterns) {
            java.util.regex.Matcher m = pattern.matcher(text);
            if (m.find()) {
                // ── Guard: skip ranges that belong to DIELECTRIC CONSTANT, not thickness ──
                // Check the text between the anchor and the range for "DIELECTRIC" context
                int anchorEnd = text.toUpperCase().indexOf(anchor.toUpperCase());
                if (anchorEnd >= 0) {
                    int rangeStart = m.start(1);
                    String between = text.substring(
                        Math.min(anchorEnd, rangeStart),
                        Math.max(anchorEnd + anchor.length(), rangeStart)
                    ).toUpperCase();
                    if (between.contains("DIELECTRIC") || between.contains("DK") || between.contains("CONSTANT")) {
                        LOGGER.info("Skipping range match near '" + anchor + "' — belongs to DIELECTRIC CONSTANT context");
                        continue;
                    }
                }

                String val1 = normalizeNumber(m.group(1));
                String val2 = normalizeNumber(m.group(2));
                
                if (isValidThickness(val1) && isValidThickness(val2)) {
                    try {
                        double d1 = Double.parseDouble(val1);
                        double d2 = Double.parseDouble(val2);
                        double avg = (d1 + d2) / 2.0;
                        
                        String avgStr = String.format(java.util.Locale.US, "%.2f", avg);
                        if (avgStr.contains(".")) {
                            avgStr = avgStr.replaceAll("0*$", "").replaceAll("\\.$", "");
                        }
                        
                        return new ExtractionMatch(avgStr, m.start(1), m.end(2));
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
            }
        }
        return null;
    }

    private static ExtractionMatch tryLooseExtractNear(String text, String anchor) {
        String flexAnchor = java.util.Arrays.stream(anchor.trim().split("\\s+"))
                .map(Pattern::quote)
                .collect(java.util.stream.Collectors.joining("\\s+"));

        // ── Phase 2: LOOSE WINDOW FALLBACK ──
        // Looks ahead, but STRICTLY requires an 'mm' unit to prevent picking up random numbers like version codes.
        // We can safely use a large window (200 chars) for wide tables because Phase 1 (Strict Adjacency) 
        // already caught any tight matches (fixing the Tolerance bug).
        Pattern loosePattern = Pattern.compile("(?is)" + flexAnchor + ".{0,200}?"
                + "([lLoO0-9Ff]+(?:[.,\\s][lLoO0-9Ff]+)?)\\s*(?:mm|MM|%|\\+|-|±)\\b");

        Matcher looseMatcher = loosePattern.matcher(text);
        if (looseMatcher.find()) {
            String raw = looseMatcher.group(1);
            String value = normalizeNumber(raw);
            if (isValidThickness(value)) {
                return new ExtractionMatch(value, looseMatcher.start(1), looseMatcher.end(1));
            }
        }

        return null;
    }

    /** Returns true only when the string parses as a decimal in [0.1, 10.0]. */
    private static boolean isValidThickness(String value) {
        if (value == null || value.isBlank()) return false;
        // Must look like a proper decimal/integer — reject anything still containing letters
        if (value.matches(".*[A-Za-z].*")) return false;
        try {
            double d = Double.parseDouble(value);
            return d >= 0.1 && d <= 10.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Normalize a numeric string: fix comma→period, remove trailing MM,
     * fix common OCR digit substitutions.
     */
    static String normalizeNumber(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String trimmed = raw.trim();
        // Prevent purely alphabetical English words like "OF" from being converted
        // to numbers ("OF" -> "06" -> evaluates to 6.0, which is a valid thickness).
        if (trimmed.equalsIgnoreCase("OF")) {
            return "";
        }

        String normalized = trimmed

                .replaceAll("(?i)\\s*mm\\s*$", "")  // Remove trailing mm (with spaces)
                .replace(',', '.')                    // European decimal comma
                .replace('l', '1')                    // OCR: lowercase L → 1
                .replace('I', '1')                    // OCR: uppercase I → 1
                .replace('O', '0')                    // OCR: uppercase O → 0
                .replace('o', '0')                    // OCR: lowercase o → 0
                .replace('F', '6')                    // OCR: uppercase F → 6
                .replace('f', '6')                    // OCR: lowercase f → 6
                // Strip leading/trailing alpha chars that OCR stuck onto the number
                .replaceAll("^[A-Za-z]+", "")
                .replaceAll("[A-Za-z]+$", "");

        // Strip ± tolerance suffix — e.g. "1.6±10%" or "1.6±10$" should give "1.6".
        // The ± character (U+00B1) or its OCR variants ("+/-", "+-") followed by
        // digits/percent must not become part of the value.
        int pmIdx = normalized.indexOf('\u00B1'); // ±
        if (pmIdx < 0) pmIdx = normalized.indexOf("+/-");
        if (pmIdx < 0) pmIdx = normalized.indexOf("+-");
        if (pmIdx >= 0) {
            normalized = normalized.substring(0, pmIdx).trim();
        }

        // Strip all remaining OCR variants of tolerance suffixes that survived the above:
        //   "1.6+10%"  → Tesseract reads "±" as "+"  then appends digits
        //   "1.6-10"   → Tesseract reads "±" as "-"  then appends digits
        //   "1.6+10"   → same
        //   "1.6 +10%" → with space (handled below after space removal)
        // Pattern: after a digit, a "+" or "-" followed by one or more digits (and optional %)
        normalized = normalized.replaceAll("(?<=[0-9])[+][/-]?\\d.*", "");  // +/- or +digits
        normalized = normalized.replaceAll("(?<=[0-9])[-]\\d{1,3}%?$", ""); // -10 or -10% at end

        // OCR often misreads the decimal point as a space (e.g. "1 6" instead of "1.6")
        if (normalized.matches("\\d+\\s+\\d+.*")) {
             normalized = normalized.replaceFirst("\\s+", ".");
        }

        // Remove spaces
        normalized = normalized.replace(" ", "");

        // Final safety: strip any remaining non-numeric suffix after the decimal value
        // e.g. "1.6%" → "1.6", "1.6mm" already stripped above, "1.6+" → "1.6"
        normalized = normalized.replaceAll("(?<=[0-9])[^0-9.]+.*$", "");
        
        return normalized;
    }
}

