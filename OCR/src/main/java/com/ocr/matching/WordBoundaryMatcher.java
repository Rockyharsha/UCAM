package com.ocr.matching;

import java.util.Locale;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Whole-word keyword matching that prevents false positives like
 * matching "PTH" inside "depth" or "NPTH" inside "ANPTHOLOGY".
 *
 * <p>Rules:</p>
 * <ul>
 *   <li>Short keywords (≤5 chars) always use {@code \b} word boundaries.</li>
 *   <li>Multi-word phrases use flexible whitespace: "SOLDER MASK" → {@code \bSOLDER\s+MASK\b}.</li>
 *   <li>Case-insensitive by default.</li>
 *   <li>Handles common OCR noise: ignores stray punctuation around words.</li>
 * </ul>
 */
public class WordBoundaryMatcher {
    private static final Logger LOGGER = Logger.getLogger(WordBoundaryMatcher.class.getName());

    /**
     * Check if the keyword exists as a whole word/phrase in the text.
     *
     * @param text    the full document text
     * @param keyword the keyword or phrase to search for
     * @return true if found as a standalone word/phrase
     */
    public static boolean containsWholeWord(String text, String keyword) {
        if (text == null || text.isEmpty() || keyword == null || keyword.isEmpty()) {
            return false;
        }

        Pattern pattern = buildPattern(keyword);
        return pattern.matcher(text).find();
    }

    /**
     * Find the first occurrence of a whole-word keyword in the text.
     *
     * @param text    the full document text
     * @param keyword the keyword to find
     * @return a {@link MatchResult} with position info, or null if not found
     */
    public static MatchResult findWholeWord(String text, String keyword) {
        if (text == null || text.isEmpty() || keyword == null || keyword.isEmpty()) {
            return null;
        }

        Pattern pattern = buildPattern(keyword);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return new MatchResult(matcher.start(), matcher.end(), matcher.group());
        }
        return null;
    }

    /**
     * Check if both keyword1 AND keyword2 exist as whole words in the text.
     * keyword2 of "-" or empty is treated as "no second keyword required".
     */
    public static boolean matchesKeywordPair(String text, String keyword1, String keyword2) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        if (keyword1 == null || keyword1.trim().isEmpty()) {
            return false;
        }

        boolean k1Found = containsWholeWord(text, keyword1.trim());
        if (!k1Found) {
            return false;
        }

        // If no second keyword, first match is enough
        if (keyword2 == null || keyword2.trim().isEmpty() || "-".equals(keyword2.trim())) {
            return true;
        }

        return containsWholeWord(text, keyword2.trim());
    }

    // ── Pattern building ────────────────────────────────────────────────

    /**
     * Build a regex pattern with word boundaries for the given keyword.
     *
     * <p>Multi-word keywords get flexible whitespace between words.
     * Single keywords get strict word boundaries on both sides.</p>
     */
    static Pattern buildPattern(String keyword) {
        String trimmed = keyword.trim();
        String normalized = normalizeForRegex(trimmed);

        // Split by whitespace to detect multi-word phrases
        String[] words = normalized.split("\\s+");

        StringBuilder regex = new StringBuilder();
        if (words.length == 1) {
            // Single word — strict word boundaries
            // Use (?<![A-Za-z]) and (?![A-Za-z]) instead of \b for better control:
            // This ensures "PTH" matches in "PTH: YES" and "PTH/NPTH" but NOT in "DEPTH"
            regex.append("(?<![A-Za-z])");
            regex.append(Pattern.quote(words[0]));
            regex.append("(?![A-Za-z])");
        } else {
            // Multi-word phrase — flexible whitespace between words
            regex.append("(?<![A-Za-z])");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) {
                    // Allow flexible separators: whitespace, hyphens, slashes
                    regex.append("[\\s\\-/]+");
                }
                regex.append(Pattern.quote(words[i]));
            }
            regex.append("(?![A-Za-z])");
        }

        return Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE);
    }

    /**
     * Normalize a keyword for regex building: strip non-essential punctuation,
     * collapse whitespace, but preserve hyphens and slashes that might
     * appear in PCB terms like "Via-in-Pad" or "PTH/NPTH".
     */
    private static String normalizeForRegex(String keyword) {
        return keyword
                .replaceAll("[^A-Za-z0-9\\s\\-/().]", " ")
                .replaceAll("\\s+", " ")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    // ── Result container ────────────────────────────────────────────────

    /**
     * Result of a word-boundary match, including position in the source text.
     */
    public static class MatchResult {
        public final int start;
        public final int end;
        public final String matchedText;

        public MatchResult(int start, int end, String matchedText) {
            this.start = start;
            this.end = end;
            this.matchedText = matchedText;
        }

        @Override
        public String toString() {
            return "MatchResult[" + start + "-" + end + ": '" + matchedText + "']";
        }
    }
}
