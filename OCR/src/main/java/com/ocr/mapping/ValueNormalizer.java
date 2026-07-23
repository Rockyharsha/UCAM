package com.ocr.mapping;

import java.util.List;
import java.util.logging.Logger;

/**
 * Normalizes raw OCR extracted values to properly match the allowed Drop-Down List (DDL)
 * options using fuzzy matching (Levenshtein distance).
 */
public class ValueNormalizer {
    private static final Logger LOGGER = Logger.getLogger(ValueNormalizer.class.getName());

    /**
     * Normalizes an extracted string to the closest allowed list value.
     * 
     * @param rawValue The raw extracted text
     * @param allowedValues The valid DDL options for this field
     * @return The best matching allowed value, or the original string if no good match
     */
    public static String normalizeToAllowedList(String rawValue, List<String> allowedValues) {
        if (rawValue == null || rawValue.isBlank() || allowedValues == null || allowedValues.isEmpty()) {
            return rawValue != null ? rawValue.trim() : "";
        }

        String rawUpper = rawValue.trim().toUpperCase();

        // 1. Check for exact match (case insensitive)
        for (String allowed : allowedValues) {
            if (rawUpper.equals(allowed.toUpperCase().trim())) {
                return allowed; // return the properly cased allowed value
            }
        }
        
        // 1.5 Special Synonyms
        if (rawUpper.contains("HAL LEAD FREE") || rawUpper.contains("LEAD FREE HAL") || 
            rawUpper.contains("HASL LEAD FREE") || rawUpper.contains("LEAD FREE HASL") || 
            rawUpper.contains("LF HAL") || rawUpper.contains("LF HASL") ||
            rawUpper.contains("HAT LEAD FREE") || rawUpper.contains("HAT. LEAD FREE") ||
            rawUpper.contains("LEAD-FREE HAL") || rawUpper.contains("LEAD-FREE HASL") ||
            rawUpper.contains("LF-HAL") || rawUpper.contains("LEAD FREE H")) {
             for (String allowed : allowedValues) {
                 if (allowed.toUpperCase().equals("LFHAL") || allowed.toUpperCase().equals("LFHASL") || allowed.toUpperCase().equals("HAL LEAD FREE")) {
                     LOGGER.fine("Lead-Free HAL synonym '" + rawValue + "' -> '" + allowed + "'");
                     return allowed;
                 }
             }
        }

        // 1.6 V-Cut / V-Score → V-Scoring synonym
        if (rawUpper.matches(".*V[\\s\\-]?CUT.*") || rawUpper.matches(".*V[\\s\\-]?SCORE\\b.*") || rawUpper.equals("VCUT") || rawUpper.equals("VSCORE")) {
            for (String allowed : allowedValues) {
                if (allowed.toUpperCase().contains("V-SCORING") || allowed.toUpperCase().contains("V SCORING")) {
                    return allowed;
                }
            }
        }

        // 1.7 Via-plugging synonyms → SM Plugging / Small Plugging
        // PDFs use many phrases for the same via-fill operation:
        //   "Plugged Vias", "Plugged Via", "Solder Mask Plugging", "SM Plugging",
        //   "Small Plugging", "Via Plugging", "Via Fill", "Resin Fill", etc.
        // Map all of them to whichever DDL option matches "SM Plugging" or "Small Plugging".
        boolean isViaPlugSynonym =
            rawUpper.contains("PLUGGED VIA")          // Plugged Vias / Plugged Via
            || rawUpper.contains("VIA PLUG")          // Via Plugging / Via Plug
            || rawUpper.contains("SM PLUG")           // SM Plugging / SM Plug
            || rawUpper.contains("SOLDER MASK PLUG")  // Solder Mask Plugging
            || rawUpper.contains("SMALL PLUGGING")    // Small Plugging
            || rawUpper.contains("SMPLUG")            // SMPlug
            || rawUpper.contains("S M PLUG")          // S M Plugging
            || rawUpper.equals("PLUGGED")             // bare PLUGGED
            || rawUpper.contains("EPOXY FILL")        // Epoxy Fill
            || rawUpper.contains("RESIN FILL")        // Resin Fill
            || rawUpper.contains("VIA FILL")          // Via Fill / Via Filling
            || rawUpper.contains("TENTED VIA");       // Tented Via
        if (isViaPlugSynonym) {
            // Prefer an exact "SM Plugging" or "Small Plugging" option first
            for (String allowed : allowedValues) {
                String au = allowed.toUpperCase().trim();
                if (au.contains("SM PLUGGING") || au.contains("SMALL PLUGGING")
                        || au.contains("SM PLUG") || au.contains("VIA FILL")) {
                    LOGGER.fine("Via-plug synonym '" + rawValue + "' -> '" + allowed + "'");
                    return allowed;
                }
            }
            // Fallback: any allowed option that contains "PLUG" or "FILL"
            for (String allowed : allowedValues) {
                String au = allowed.toUpperCase().trim();
                if (au.contains("PLUG") || au.contains("FILL")) {
                    LOGGER.fine("Via-plug synonym fallback '" + rawValue + "' -> '" + allowed + "'");
                    return allowed;
                }
            }
        }

        // 1.8 OSP synonyms — Heat Proof Pre-Flux (耐熱プリフラックス) is the Shindegen/Japanese
        // name for OSP (Organic Solderability Preservative) surface finish.
        // Also covers common OCR variants: PREFLUX, PRE-FLUX, PRE FLUX, ORGANIC PRESERVATIVE.
        boolean isOspSynonym =
            rawUpper.contains("HEAT PROOF PRE") ||     // Heat Proof Pre-Flux / Preflux
            rawUpper.contains("HEAT-PROOF PRE") ||
            rawUpper.contains("PREFLUX") ||
            rawUpper.contains("PRE-FLUX") ||
            rawUpper.contains("PRE FLUX") ||
            rawUpper.contains("ORGANIC SOLDERABILITY") ||
            rawUpper.contains("ORGANIC PRESERV");
        if (isOspSynonym) {
            for (String allowed : allowedValues) {
                if (allowed.toUpperCase().trim().contains("OSP")) {
                    LOGGER.fine("OSP/Pre-Flux synonym '" + rawValue + "' -> '" + allowed + "'");
                    return allowed;
                }
            }
        }

        // 2. Check for substring match
        for (String allowed : allowedValues) {
            String allowedUpper = allowed.toUpperCase().trim();
            if (rawUpper.contains(allowedUpper) || allowedUpper.contains(rawUpper)) {
                LOGGER.fine("Substring normalization: '" + rawValue + "' -> '" + allowed + "'");
                return allowed;
            }
        }

        // 3. Advanced Semantic Fuzzy match (Levenshtein + Dice Coefficient)
        String bestMatch = rawValue;
        double bestScore = 0.0;
        int minDistance = Integer.MAX_VALUE;

        for (String allowed : allowedValues) {
            String allowedUpper = allowed.toUpperCase().trim();
            
            int distance = levenshteinDistance(rawUpper, allowedUpper);
            double diceScore = diceCoefficient(rawUpper, allowedUpper);
            
            // Allow ~1 error per 4 characters for Levenshtein, but minimum 1
            int maxAllowedDist = Math.max(1, allowedUpper.length() / 4);

            // A good match is either within edit distance OR has high n-gram similarity (> 0.65)
            // Calculate a combined score to pick the best overall match
            double lenMax = Math.max(rawUpper.length(), allowedUpper.length());
            double levScore = lenMax == 0 ? 0 : Math.max(0, 1.0 - (distance / lenMax));
            double combinedScore = (levScore * 0.4) + (diceScore * 0.6);

            if ((distance <= maxAllowedDist || diceScore > 0.65) && combinedScore > bestScore) {
                bestScore = combinedScore;
                minDistance = distance;
                bestMatch = allowed;
            }
        }

        if (!bestMatch.equals(rawValue)) {
             LOGGER.info(String.format("Advanced fuzzy normalization: '%s' -> '%s' (dist: %d, dice: %.2f)", rawValue, bestMatch, minDistance, bestScore));
             return bestMatch;
        }

        // 4. Special cases (Yes/No vs checked/unchecked logic)
        if (isYesLike(rawUpper) && allowedValues.contains("Yes")) return "Yes";
        if (isNoLike(rawUpper) && allowedValues.contains("No")) return "No";

        // IMPORTANT: If we reach here, it means the raw value did not match any of the allowed DDL options.
        // Return null instead of the raw value to prevent saving garbage OCR text like "veya" into Dropdown fields.
        return null;
    }

    /**
     * Compute Levenshtein edit distance between two strings.
     * Standard dynamic programming implementation — no external dependency.
     */
    private static int levenshteinDistance(String a, String b) {
        if (a == null || b == null) return Integer.MAX_VALUE;
        int lenA = a.length();
        int lenB = b.length();

        int[] prev = new int[lenB + 1];
        int[] curr = new int[lenB + 1];

        for (int j = 0; j <= lenB; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= lenA; i++) {
            curr[0] = i;
            for (int j = 1; j <= lenB; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                    Math.min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                );
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[lenB];
    }

    private static boolean isYesLike(String val) {
        return val.equals("Y") || val.equals("YES") || val.equals("[X]") || val.equals("[V]");
    }

    private static boolean isNoLike(String val) {
        return val.equals("N") || val.equals("NO") || val.equals("NONE") || val.equals("NA") || val.equals("N/A") || val.equals("-");
    }

    /**
     * Compute Sorensen-Dice coefficient using character bigrams.
     * Excellent for handling word reordering ("GREEN MATTE" vs "MATTE GREEN") 
     * and partial OCR string corruption.
     */
    public static double diceCoefficient(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        if (s1.equals(s2)) return 1.0;
        
        // Remove spaces for bigram calculation to be robust against OCR spacing issues
        String clean1 = s1.replace(" ", "");
        String clean2 = s2.replace(" ", "");
        
        if (clean1.length() < 2 || clean2.length() < 2) {
            return clean1.equals(clean2) ? 1.0 : 0.0;
        }

        java.util.List<String> bigrams1 = new java.util.ArrayList<>();
        for (int i = 0; i < clean1.length() - 1; i++) {
            bigrams1.add(clean1.substring(i, i + 2));
        }
        
        java.util.List<String> bigrams2 = new java.util.ArrayList<>();
        for (int i = 0; i < clean2.length() - 1; i++) {
            bigrams2.add(clean2.substring(i, i + 2));
        }

        int intersection = 0;
        for (String bigram : bigrams1) {
            if (bigrams2.remove(bigram)) {
                intersection++;
            }
        }

        return (2.0 * intersection) / (clean1.length() - 1 + clean2.length() - 1);
    }
}
