package com.ocr.matching;

import com.ocr.models.ExtractionMatch;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Matches values near a specific keyword label by examining a "context window"
 * of text around the label.
 */
public class ContextWindowMatcher {
    private static final Logger LOGGER = Logger.getLogger(ContextWindowMatcher.class.getName());

    private static final int WINDOW_SIZE = 250; // Characters to look ahead (extended for better coverage)

    /**
     * Finds a target keyword, and then searches the subsequent text window
     * for any of the allowed options.
     * 
     * @param text     The full document text
     * @param label    The anchor label to search for (e.g., "Solder Mask Color")
     * @param options  List of allowed values to find nearby
     * @return The best matching option as an ExtractionMatch, or null if none found
     */
    public static ExtractionMatch extractFromWindow(String text, String label, java.util.List<String> options) {
        if (text == null || text.isBlank() || label == null || label.isBlank() || options == null || options.isEmpty()) {
            return null;
        }

        // Build a flexible regex for the label that tolerates internal newlines/spaces
        String flexLabel = Arrays.stream(label.trim().split("\\s+"))
                .map(Pattern::quote)
                .collect(Collectors.joining("\\s+"));
        
        Pattern labelPattern = Pattern.compile("(?i)" + flexLabel);
        Matcher labelMatcher = labelPattern.matcher(text);

        String bestMatch = "";
        int bestDistance = Integer.MAX_VALUE;
        int bestAbsoluteStart = -1;
        int bestAbsoluteEnd = -1;
        
        // Prioritize longer, more specific options first
        java.util.List<String> sortedOptions = new java.util.ArrayList<>(options);
        sortedOptions.sort((a, b) -> Integer.compare(b.length(), a.length()));

        while (labelMatcher.find()) {
            int labelIdx = labelMatcher.start();
            
            // Define search window: 50 characters before, 250 characters after
            int windowStartIdx = Math.max(0, labelIdx - 50);
            int windowEndIdx = Math.min(labelMatcher.end() + WINDOW_SIZE, text.length());
            String window = text.substring(windowStartIdx, windowEndIdx);

            for (String option : sortedOptions) {
                if (option == null || option.isBlank()) continue;
                
                // Flexible regex for the option as well (in case options have spaces)
                String flexOption = Arrays.stream(option.trim().split("\\s+"))
                        .map(Pattern::quote)
                        .collect(Collectors.joining("\\s+"));
                
                Pattern p = Pattern.compile("(?i)\\b" + flexOption + "\\b");
                Matcher m = p.matcher(window);
                
                while (m.find()) {
                    // Calculate absolute position in the RAW text (perfect match for UI highlighting)
                    int absStart = windowStartIdx + m.start();
                    int absEnd = windowStartIdx + m.end();
                    
                    // Filter out fake "NO"s
                    if (option.toUpperCase().equals("NO")) {
                        String beforeMatch = window.substring(0, m.start()).trim().toUpperCase();
                        if (beforeMatch.endsWith("DRAWING") || beforeMatch.endsWith("PART") || 
                            beforeMatch.endsWith("ECO") || beforeMatch.endsWith("FILE") || beforeMatch.endsWith("REV")) {
                            continue; // Skip this fake NO
                        }
                    }
                    
                    // Filter out "BOTH" stolen by Final Finish Side from Legend/SM lines
                    if (option.toUpperCase().contains("BOTH") && label.toUpperCase().contains("FINISH")) {
                        // Check the text before AND around the match for legend/mask context
                        String beforeMatch = window.substring(0, m.start()).trim().toUpperCase();
                        // Also get the full line containing this "BOTH" to check broader context
                        int matchAbsPos = windowStartIdx + m.start();
                        int lineStartPos = text.lastIndexOf('\n', matchAbsPos);
                        if (lineStartPos < 0) lineStartPos = 0;
                        int lineEndPos = text.indexOf('\n', matchAbsPos);
                        if (lineEndPos < 0) lineEndPos = text.length();
                        String fullLine = text.substring(lineStartPos, lineEndPos).toUpperCase();
                        
                        if (beforeMatch.endsWith("LEGEND ON") || beforeMatch.endsWith("SILKSCREEN ON") || 
                            beforeMatch.endsWith("LEGEND") || beforeMatch.endsWith("SILKSCREEN") ||
                            fullLine.contains("LEGEND") || fullLine.contains("SILKSCREEN") ||
                            fullLine.contains("SILK SCREEN") || fullLine.contains("MARKING") ||
                            fullLine.contains("LEGEND ON BOTH") || fullLine.contains("LP ON BOTH")) {
                            continue;
                        }
                    }
                    
                    // Calculate distance from the end of the label to the start of the match
                    int distance = Math.abs(absStart - labelMatcher.end());
                    
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestAbsoluteStart = absStart;
                        bestAbsoluteEnd = absEnd;
                        // Retrieve exact capitalization from text if possible, else use option
                        bestMatch = option; 
                    } else if (distance == bestDistance) {
                        // If same distance, prefer the longer option (which was checked first)
                        // Wait, if it was checked first, it's ALREADY bestMatch!
                        // So we don't need to do anything.
                    }
                }
                if (bestMatch != null && option.equals(bestMatch)) {
                    // It matched! Let's log it.
                    LOGGER.info("Matched option '" + option + "' at dist " + bestDistance);
                }
            }
        }
        
        if (!bestMatch.isEmpty()) {
            LOGGER.info("Context match: Label '" + label + "' -> '" + bestMatch + "' (dist: " + bestDistance + ")");
            return new ExtractionMatch(bestMatch, bestAbsoluteStart, bestAbsoluteEnd);
        }
        
        return null;
    }

    /**
     * Extracts a free-text value immediately following one of the given labels.
     *
     * <p><b>Priority 2a — TF-IDF token scoring:</b> Instead of returning the first
     * word after the anchor, this method now scans ALL candidate tokens in the
     * context window (up to 80 chars), scores each one using
     * {@link #scoreToken(String, List)}, and returns the highest-scoring candidate.
     * This fixes cases where OCR garbage ("Ch", single letters, numbers) was being
     * returned instead of a meaningful value like "Yes", "HASL", or "ENIG".</p>
     *
     * @param text       full document text
     * @param allowYesNo whether Yes/No are acceptable values
     * @param labels     anchor labels to search for
     * @return the best matching free-text value, or null
     */
    public static ExtractionMatch extractFreeText(String text, boolean allowYesNo, String... labels) {
        if (text == null || text.isBlank()) return null;

        for (String label : labels) {
            if (label == null || label.isBlank()) continue;

            String flexLabel = Arrays.stream(label.trim().split("\\s+"))
                    .map(Pattern::quote)
                    .collect(Collectors.joining("\\s+"));

            // Anchor: label followed by optional separators
            Pattern p = Pattern.compile("(?i)" + flexLabel + "\\s*(?:[:=\\-|]*)\\s*");
            Matcher m = p.matcher(text);

            if (m.find()) {
                int start = m.end();
                int end   = Math.min(start + 80, text.length()); // scan 80 chars
                String snippet = text.substring(start, end);

                // ── PRIORITY 2a: Score all candidate tokens ─────────────────────
                // Tokenize the snippet, score each token, keep the best.
                Pattern tokenPat = Pattern.compile("([a-zA-Z][a-zA-Z0-9\\-/]*)(?:\\s+[a-zA-Z][a-zA-Z0-9\\-/]*)?");
                Matcher tok = tokenPat.matcher(snippet);

                String bestVal  = null;
                int    bestScore = Integer.MIN_VALUE;
                int    bestStart = -1;

                while (tok.find()) {
                    String candidate = tok.group().trim();
                    if (candidate.isBlank()) continue;

                    // Skip if either word is a common field label (avoid picking up the next label)
                    String[] parts = candidate.split("\\s+");
                    if (parts.length >= 1 && isCommonLabel(parts[0].toUpperCase())) continue;

                    // Skip pure Yes/No if not allowed
                    if (!allowYesNo && (candidate.equalsIgnoreCase("YES") || candidate.equalsIgnoreCase("NO"))) continue;

                    int score = scoreToken(candidate, null);
                    if (score > bestScore) {
                        bestScore = score;
                        bestVal   = candidate;
                        bestStart = start + tok.start();
                    }

                    // Stop searching once we hit a good PCB-domain token
                    if (score >= 50) break;
                }
                // ────────────────────────────────────────────────────────────────

                if (bestVal != null && bestVal.length() >= 2) {
                    // Trim to the first "word" if multi-word and second word is a label
                    String[] parts = bestVal.split("\\s+");
                    if (parts.length > 1 && isCommonLabel(parts[1].toUpperCase())) {
                        bestVal = parts[0];
                    }
                    LOGGER.info("Free text context match (scored " + bestScore + "): Label '" + label
                            + "' -> '" + bestVal + "'");
                    return new ExtractionMatch(bestVal.trim(), bestStart, bestStart + bestVal.trim().length());
                }
            }
        }
        return null;
    }

    // ── Token scorer (Priority 2a) ─────────────────────────────────────────────

    /**
     * Scores a candidate token for relevance as a PCB field value.
     *
     * <p>Scoring rules (inspired by TF-IDF, adapted for the PCB domain):
     * <ul>
     *   <li>+100 if the token is in the provided DDL options list</li>
     *   <li>+80  if the token is a recognised PCB domain value (HASL, ENIG, GREEN, …)</li>
     *   <li>+30  if the token is a generic meaningful word (≥ 4 letters)</li>
     *   <li>−50  if the token is purely numeric</li>
     *   <li>−80  if the token is a common English stopword</li>
     *   <li>−100 if the token is a single character or obvious OCR noise</li>
     * </ul>
     * </p>
     *
     * @param token      the candidate text to score
     * @param ddlOptions the DDL option list for this field (may be null)
     * @return numeric score — higher is better
     */
    public static int scoreToken(String token, List<String> ddlOptions) {
        if (token == null || token.isBlank()) return -200;
        String upper = token.trim().toUpperCase();

        // Hard filter: single char or known noise
        if (upper.length() == 1) return -100;
        if (upper.matches("[^A-Z0-9]+ ")) return -100;  // purely punctuation

        // +100 if it exactly matches a DDL option
        if (ddlOptions != null) {
            for (String opt : ddlOptions) {
                if (opt != null && opt.trim().toUpperCase().equals(upper)) return 100;
            }
        }

        // +80 for recognised PCB domain values
        if (PCB_DOMAIN_VALUES.stream().anyMatch(upper::contains)) return 80;

        // −80 for English stopwords
        if (STOPWORDS.stream().anyMatch(sw -> sw.equalsIgnoreCase(upper))) return -80;

        // −50 for purely numeric tokens
        if (upper.matches("[0-9]+([.,][0-9]+)?")) return -50;

        // +30 for a meaningful word (≥ 4 letters)
        if (upper.length() >= 4) return 30;

        // +10 default — short alphanumeric
        return 10;
    }

    // ── Domain vocabulary ──────────────────────────────────────────────────────

    /** PCB domain values that get a high score in the token scorer. */
    private static final List<String> PCB_DOMAIN_VALUES = Arrays.asList(
        // Surface finishes
        "HASL", "LFHAL", "LF HAL", "ENIG", "OSP", "IMAG", "IMMERSION", "SILVER",
        "GOLD", "ELECTROLYTIC", "HARD GOLD", "SOFT GOLD", "PREFLUX", "PRE-FLUX",
        // SM / Legend colours
        "GREEN", "RED", "BLUE", "BLACK", "WHITE", "YELLOW", "PURPLE",
        "MATT", "MATTE", "GLOSS",
        // Yes/No variants
        "YES", "NO", "REQUIRED", "NOT REQUIRED", "EXIST", "NONE",
        // Via/Scoring
        "PLUGGED", "TENTED", "FILLED", "EPOXY", "RESIN", "SCORING", "V-CUT",
        // PTH/NPTH
        "PTH", "NPTH", "MIXED",
        // Laminate / material
        "FR4", "FR-4", "HIGH TG", "HALOGEN", "POLYIMIDE", "ROGERS"
    );

    /** Common English stopwords that should NOT be returned as field values. */
    private static final List<String> STOPWORDS = Arrays.asList(
        "THE", "AND", "FOR", "WITH", "ARE", "THIS", "THAT", "FROM", "ALL",
        "IN", "ON", "OF", "TO", "AT", "BY", "IS", "IT", "OR", "AS",
        "BE", "WAS", "HAS", "NOT", "BUT", "ANY"
    );


    private static boolean isCommonLabel(String word) {
        String[] labels = {
            "BOARD", "THICKNESS", "COPPER", "LAYER", "FINISH", "MASK", "PTH",
            "REQUIRED", "SPECIFICATION", "PRINTING", "COLOR", "COLOUR",
            "SIDE", "TYPE", "SIZE", "NOTES", "NOTE", "DRAWING",
            "SCORING", "IMPEDANCE", "VIA", "CARBON", "PEELABLE",
            "EDGE", "PRESS", "FIT", "PLATING", "MANUFACTURING",
            "LEGEND", "SOLDER", "SURFACE", "FINAL", "DRILL", "TOLERANCE"
        };
        for (String l : labels) {
            if (l.equals(word)) return true;
        }
        return false;
    }
}

