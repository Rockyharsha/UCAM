package com.ocr.matching;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Expands common PCB manufacturing abbreviations into their full-form
 * equivalents to improve field matching accuracy.
 *
 * <p>Problem: PCB specification sheets routinely use abbreviations that
 * the keyword matcher cannot find:
 * <ul>
 *   <li>"LP" → Legend Printing</li>
 *   <li>"SM" → Solder Mask</li>
 *   <li>"PSM" → Peelable Solder Mask</li>
 *   <li>"SS" / "CS" → Solder Side / Component Side</li>
 * </ul>
 *
 * <p>Solution: This preprocessor creates an expanded copy of the text where
 * abbreviations are appended with their full forms (not replaced, to preserve
 * both forms for matching). The original text is preserved for highlighting.</p>
 */
public class AbbreviationExpander {
    private static final Logger LOGGER = Logger.getLogger(AbbreviationExpander.class.getName());

    /**
     * Map of abbreviation patterns (word-boundary regex) → full expansion.
     * Using LinkedHashMap to preserve insertion order (longer/more specific first).
     */
    private static final Map<Pattern, String> EXPANSIONS = new LinkedHashMap<>();

    static {
        // More specific/longer abbreviations first to avoid partial matches
        
        // Legend Printing
        addExpansion("LP", "LEGEND PRINTING");
        
        // Solder Mask variants
        addExpansion("PISM", "PHOTO IMAGEABLE SOLDER MASK");
        addExpansion("PSM", "PEELABLE SOLDER MASK");
        addExpansion("LPI", "LIQUID PHOTO IMAGEABLE SOLDER MASK");
        
        // Surface Finish types
        addExpansion("HASL", "HOT AIR SOLDER LEVELING HASL");
        addExpansion("ENIG", "ELECTROLESS NICKEL IMMERSION GOLD ENIG");
        addExpansion("ENEPIG", "ELECTROLESS NICKEL ELECTROLESS PALLADIUM IMMERSION GOLD ENEPIG");
        addExpansion("OSP", "ORGANIC SOLDERABILITY PRESERVATIVE OSP");
        addExpansion("SMOBC", "SOLDER MASK OVER BARE COPPER");
        
        // Via technology
        addExpansion("VIP", "VIA IN PAD");
        
        // Board sides
        addExpansion("\\bSS\\b", "SOLDER SIDE");
        addExpansion("\\bCS\\b", "COMPONENT SIDE");
        
        // Standards and specs
        addExpansion("ROHS", "RESTRICTION OF HAZARDOUS SUBSTANCES ROHS");
        addExpansion("IPC", "IPC STANDARDS");
        
        // Material
        addExpansion("FR4", "FR4 GLASS EPOXY LAMINATE");
        addExpansion("CEM", "COMPOSITE EPOXY MATERIAL");
        addExpansion("\\bTG\\b", "GLASS TRANSITION TEMPERATURE TG");
        
        // Manufacturing
        addExpansion("\\bBBT\\b", "BARE BOARD TEST");
        addExpansion("\\bPDR\\b", "PRELIMINARY DESIGN REVIEW");
        addExpansion("\\bSMT\\b", "SURFACE MOUNT TECHNOLOGY");
        addExpansion("\\bTHT\\b", "THROUGH HOLE TECHNOLOGY");
    }

    /**
     * Helper to add an expansion. Wraps the abbreviation with word boundary
     * patterns if not already wrapped.
     */
    private static void addExpansion(String abbreviation, String expansion) {
        String regex;
        if (abbreviation.contains("\\b")) {
            regex = abbreviation;
        } else {
            // Use look-behind/look-ahead for letter boundaries
            regex = "(?<![A-Za-z])" + Pattern.quote(abbreviation) + "(?![A-Za-z])";
        }
        EXPANSIONS.put(
            Pattern.compile(regex, Pattern.CASE_INSENSITIVE),
            expansion
        );
    }

    /**
     * Expand abbreviations in the text. The original abbreviation is kept,
     * and the expansion is appended after it in parentheses.
     *
     * <p>Example: "LP IN WHITE" → "LP (LEGEND PRINTING) IN WHITE"</p>
     *
     * @param text the original OCR-extracted text
     * @return text with abbreviations expanded
     */
    public static String expand(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }

        String result = text;
        int expansionCount = 0;

        for (Map.Entry<Pattern, String> entry : EXPANSIONS.entrySet()) {
            Pattern pattern = entry.getKey();
            String expansion = entry.getValue();
            
            Matcher matcher = pattern.matcher(result);
            if (matcher.find()) {
                // Only expand the first occurrence to avoid cluttering
                String matched = matcher.group();
                String replacement = matched + " (" + expansion + ")";
                result = matcher.replaceFirst(Matcher.quoteReplacement(replacement));
                expansionCount++;
                LOGGER.fine("Expanded: '" + matched + "' → '" + replacement + "'");
            }
        }

        if (expansionCount > 0) {
            LOGGER.info("Expanded " + expansionCount + " abbreviations in text");
        }

        return result;
    }

    /**
     * Get the expansion for a specific abbreviation without modifying text.
     * Useful for lookups during keyword matching.
     *
     * @param abbreviation the abbreviation to look up
     * @return the expansion, or null if no expansion is defined
     */
    public static String getExpansion(String abbreviation) {
        if (abbreviation == null || abbreviation.isBlank()) {
            return null;
        }

        String upper = abbreviation.trim().toUpperCase();
        for (Map.Entry<Pattern, String> entry : EXPANSIONS.entrySet()) {
            Matcher matcher = entry.getKey().matcher(upper);
            if (matcher.matches() || matcher.find()) {
                return entry.getValue();
            }
        }
        return null;
    }
}
