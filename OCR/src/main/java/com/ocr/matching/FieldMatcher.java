package com.ocr.matching;

import com.ocr.models.ExtractedField;
import com.ocr.models.ExtractionMatch;
import com.ocr.models.ExtractionRule;
import com.ocr.mapping.ValueNormalizer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Main orchestrator for matching fields in OCR text.
 * Applies different strategies based on field definitions.
 *
 * <p>Enhanced strategies (v3):</p>
 * <ol>
 *   <li>Pre-processing: Note section isolation</li>
 *   <li>Inline color pattern detection for SM Color and Legend Color fields</li>
 *   <li>"REQUIRED" / "NOT REQUIRED" detection for Yes/No DDL fields</li>
 *   <li>Abbreviation+Color pattern (e.g., "LP IN WHITE")</li>
 *   <li>Note-line scanning for fields buried in NOTES sections</li>
 *   <li>Field priority ordering to prevent cross-contamination</li>
 *   <li>Traditional keyword-anchored matching (existing strategies)</li>
 *   <li>Absolute coordinate tracking ensures exact UI highlighting</li>
 * </ol>
 */
public class FieldMatcher {
    private static final Logger LOGGER = Logger.getLogger(FieldMatcher.class.getName());
    
    private final List<ExtractionRule> rules;

    // Colors commonly found in PCB spec sheets
    // Keep longest multi-word colours FIRST so the alternation is greedy-correct
    private static final String[] PCB_COLORS = {
        "THERMAL WHITE", "DARK GREEN", "MATTE GREEN", "MATTE BLACK",
        "GLOSSY GREEN", "GLOSSY BLACK", "SKY BLUE", "WHITE LED",
        "GREEN", "RED", "BLUE", "BLACK", "WHITE", "YELLOW",
        "ORANGE", "PURPLE", "PINK", "GREY", "GRAY",
        // Common OCR Typos
        "ELUE", "8LUE", "GPEEN", "CREEN", "ELACK", "8LACK", "WH1TE", "WH]TE", "VVHITE"
    };

    // Separator between a label and its value in a PCB spec table.
    // Covers: ":", "=", "-", "|", TAB, multiple spaces, or a newline+optional spaces.
    private static final String SEP =
        "\\s*(?:[:=\\-|]|\\r?\\n[ \\t]*)\\s*";

    // Pattern for matching "SOLDER MASK (COLOR)" or "SM (COLOR)" or "SOLDER MASK: COLOR" or "MASKING BLACK"
    // Also matches "SOLDER RESIST" (Shindegen Japanese format label for solder mask).
    // The separator is made generous to cope with table/cell layouts.
    // NOTE: OCR sometimes reads "MASKING" as "MAKING" (drops the S) — both variants are included.
    private static final Pattern SM_COLOR_PATTERN = Pattern.compile(
        "(?:SOLDER\\s*(?:MAS[KTH]|RESIST)|SOLDERMAS[KTH]|\\bSM\\b|\\bMASKING\\b|\\bMAKING\\b)" +
        "(?:\\s*(?:COLOR|COLOUR))?" +         // optional "COLOR" label
        "\\s*(?:[:=\\-|]|\\r?\\n)?\\s*" +     // any optional punctuation separator incl. newline
        "(?:[\\(\\[]\\s*)?(" + buildColorAlternation() + ")(?:\\s*[\\)\\]])?",
        Pattern.CASE_INSENSITIVE
    );

    // Pattern for detecting "COLOR" + "SM/SOLDER MASK" in reverse order
    private static final Pattern SM_COLOR_REVERSE = Pattern.compile(
        "(" + buildColorAlternation() + ")\\s+" +
        "(?:SOLDER\\s*MAS[KTH]|SOLDERMAS[KTH]|\\bSM\\b|\\bMASKING\\b|\\bMAKING\\b)",
        Pattern.CASE_INSENSITIVE
    );

    // Pattern for "LEGEND PRINTING WHITE" or "LEGEND = WHITE" or "SILKSCREEN COLOR: WHITE"
    private static final Pattern LEGEND_COLOR_PATTERN = Pattern.compile(
        "(?:LEGEND\\s*PRINT(?:ING)?|\\bLEGEND\\b|SILK\\s*SCREEN|SILKSCREEN|IDENT)\\s*" +
        "(?:IN\\s+|COLOR\\s*[:=]?\\s*|COLOUR\\s*[:=]?\\s*|[:=\\-]?\\s*)" +
        "(" + buildColorAlternation() + ")",
        Pattern.CASE_INSENSITIVE
    );

    // Pattern for detecting "COLOR" + "LP/LEGEND" in reverse order too
    private static final Pattern LEGEND_COLOR_REVERSE = Pattern.compile(
        "(" + buildColorAlternation() + ")\\s+" +
        "(?:LEGEND\\s*PRINT(?:ING)?|SILK\\s*SCREEN|SILKSCREEN|IDENT)",
        Pattern.CASE_INSENSITIVE
    );

    public FieldMatcher(List<ExtractionRule> rules) {
        this.rules = rules;
    }

    /**
     * Process text to extract all known fields based on the rules.
     */
    public Map<String, ExtractedField> extractFields(String text) {
        Map<String, ExtractedField> results = new HashMap<>();
        
        if (text == null || text.isBlank()) {
             return results;
        }

        // ━━━ Pre-processing Pipeline ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

        // Step 1: Extract note lines for targeted Yes/No scanning
        // We use the raw text to ensure all regex matches align perfectly with 
        // the original string offsets for accurate UI highlighting.
        List<String> noteLines = NoteSectionParser.extractNoteLines(text);

        // ━━━ Field Extraction with Priority Ordering ━━━━━━━━━━━━━━━━━━━━

        // Track which values have been assigned to prevent cross-contamination
        Set<String> assignedColors = new HashSet<>();

        // Sort rules by priority: specific fields first, then broad ones
        List<ExtractionRule> orderedRules = orderByPriority(rules);

        for (ExtractionRule rule : orderedRules) {
            // Skip if already extracted
            if (results.containsKey(rule.getMenuName())) {
                continue;
            }

            ExtractedField field = extractSingleField(text, noteLines, rule, assignedColors);
            if (field != null) {
                field.setRuleId(rule.getMenuName());
                results.put(rule.getMenuName(), field);

                // Track assigned colors to prevent cross-contamination
                if (isColorField(rule.getMenuName())) {
                    assignedColors.add(field.getValue().toUpperCase().trim());
                }
            }
        }
        
        // ━━━ Post-processing: Auto-derive "Final Finish Side" ━━━━━━━━━━━━━━━━
        // If the document didn't explicitly state the finish side, infer it from
        // whether a CS-side finish and/or SS-side finish was extracted.
        // Field names as they appear in idoc fields.xlsx:
        //   "Final Finish Type - CS"  →  component side finish
        //   "Final Finish Type - SS"  →  solder side finish
        //   "Final Finish Side"       →  DDL: Component Side | Solder Side | Both
        autoDeriveFinalFinishSide(results);

        return results;
    }

    /**
     * Auto-derive "Final Finish Side" from the presence of CS / SS finish type fields.
     *
     * <p>Logic (applied only when "Final Finish Side" was NOT found in the document):
     * <ul>
     *   <li>Both CS and SS found → {@code Both}
     *   <li>Only CS found        → {@code Component Side}
     *   <li>Only SS found        → {@code Solder Side}
     * </ul>
     *
     * <p>The exact DDL option strings come from idoc fields.xlsx:
     * {@code Solder Side, Component Side, Both}
     */
    private void autoDeriveFinalFinishSide(Map<String, ExtractedField> results) {
        // Find the canonical "Final Finish Side" key (case-insensitive search)
        String finishSideKey = null;
        for (String key : results.keySet()) {
            if (key.toUpperCase().contains("FINAL FINISH SIDE")) {
                finishSideKey = key;
                break;
            }
        }

        // Only auto-fill if it was NOT extracted from the document
        if (finishSideKey != null) {
            LOGGER.info("Final Finish Side already found in document: " +
                    results.get(finishSideKey).getValue() + " — skipping auto-derive");
            return;
        }

        // Check for CS finish field
        boolean hasCS = false;
        boolean hasSS = false;
        for (Map.Entry<String, ExtractedField> entry : results.entrySet()) {
            String keyUpper = entry.getKey().toUpperCase();
            String val = entry.getValue().getValue();
            boolean hasValue = val != null && !val.isBlank()
                    && !val.equalsIgnoreCase("(not found)");

            if (keyUpper.contains("FINAL FINISH TYPE") && keyUpper.contains("CS") && hasValue) {
                hasCS = true;
                LOGGER.info("Auto-derive: found Final Finish Type CS = " + val);
            }
            if (keyUpper.contains("FINAL FINISH TYPE") && keyUpper.contains("SS") && hasValue) {
                hasSS = true;
                LOGGER.info("Auto-derive: found Final Finish Type SS = " + val);
            }
        }

        if (!hasCS && !hasSS) {
            LOGGER.info("Auto-derive: no CS or SS finish type found — Final Finish Side not set");
            return;
        }

        // Determine the value using the exact DDL option strings from idoc fields.xlsx
        String derivedValue;
        if (hasCS && hasSS) {
            derivedValue = "Both";
        } else if (hasCS) {
            derivedValue = "Component Side";
        } else {
            derivedValue = "Solder Side";
        }

        // Find the actual field name key for "Final Finish Side" from our rules
        // so we store it under the right name (rules may vary in exact casing)
        String sideFieldName = "Final Finish Side"; // fallback
        for (ExtractionRule rule : rules) {
            if (rule.getMenuName().toUpperCase().contains("FINAL FINISH SIDE")) {
                sideFieldName = rule.getMenuName();
                break;
            }
        }

        ExtractedField derivedField = new ExtractedField(sideFieldName, derivedValue, 0.95);
        derivedField.setStartIndex(-1); // no exact position — derived, not matched
        derivedField.setEndIndex(-1);
        results.put(sideFieldName, derivedField);

        LOGGER.info("Auto-derived Final Finish Side = '" + derivedValue +
                "' (CS=" + hasCS + ", SS=" + hasSS + ")");
    }

    /**
     * Order rules by priority to prevent cross-field contamination.
     * More specific fields go first.
     */
    private List<ExtractionRule> orderByPriority(List<ExtractionRule> rules) {
        List<ExtractionRule> ordered = new ArrayList<>(rules);
        ordered.sort((a, b) -> {
            int pa = getPriority(a.getMenuName());
            int pb = getPriority(b.getMenuName());
            return Integer.compare(pa, pb);
        });
        return ordered;
    }

    private int getPriority(String menuName) {
        String upper = menuName.toUpperCase();
        // Numeric fields first (highest confidence)
        if (upper.contains("THICKNESS")) return 1;
        // PTH/NPTH next (distinctive keywords)
        if (upper.contains("PTH OR NPTH")) return 2;
        // SM Color before Legend Color (prevent "SOLDER MASK GREEN" → Legend)
        if (upper.contains("SM COLOR")) return 3;
        // SM Curing, SM Finish before Legend
        if (upper.contains("SM CURING") || upper.contains("SM FINISH")) return 4;
        // Legend Color after SM Color
        if (upper.contains("LEGEND COLOR")) return 5;
        // Final Finish Side
        if (upper.contains("FINISH SIDE") || upper.contains("FINAL FINISH")) return 6;
        // DDL fields with specific options
        if (upper.contains("SCORING") || upper.contains("VIA FILLING")) return 7;
        // Yes/No fields last (broadest match)
        return 8;
    }

    private ExtractedField extractSingleField(String text,
                                               List<String> noteLines,
                                               ExtractionRule rule,
                                               Set<String> assignedColors) {
        String menuName = rule.getMenuName().toUpperCase();
        String type = rule.getSqlFieldType().trim();
        boolean hasListValues = rule.getListValues() != null && !rule.getListValues().isEmpty();
        
        ExtractionMatch match = null;
        double confidence = 0.0;

        // ━━━ Strategy 0: Inline Pattern Detection (SM Color, Legend Color) ━━━
        if (menuName.contains("SM COLOR")) {
            match = extractSmColor(text);
            if (match != null && !match.isEmpty()) {
                // If a color is found generically, we can use it for both SM fields
                confidence = 0.92;
            }
        }

        if (match == null && (menuName.contains("LEGEND COLOR") || menuName.contains("LEGEND PRINT"))) {
            // ── First: check for "LEGEND ON BOTH SIDE" → both CS and SS get the same color ──
            match = extractLegendBothSide(text);
            if (match != null && !match.isEmpty()) {
                confidence = 0.93;
            }

            if (match == null) {
                match = extractLegendColor(text);
                if (match != null && !match.isEmpty()) {
                    String val = match.getValue().toUpperCase().trim();
                    // Don't assign if it's the same color already assigned to SM Color
                    if (assignedColors.contains(val)) {
                        // Only conflict if it looks like it was from a SM context
                        // If it was found via LP pattern, it's a genuine Legend color
                        ExtractionMatch lpMatch = extractLegendColorFromLP(text);
                        if (lpMatch != null && !lpMatch.isEmpty()) {
                            match = lpMatch;
                            confidence = 0.93;
                        } else {
                            match = null;
                        }
                    } else {
                        confidence = 0.91;
                    }
                }
            }
        }

        // ━━━ Strategy 1: Numeric Fields (e.g. PCB Thickness) ━━━
        if (match == null && type.toLowerCase().contains("numeric")) {
            String[] anchors = rule.getKeywords().toArray(new String[0]);
            match = NumericExtractor.extractNearAnchor(text, anchors);
            if (match != null && !match.isEmpty()) {
                confidence = 0.9;
                // Priority 2b: tolerance is detected and logged here but NOT added to the output value.
                // Only the clean nominal (e.g. "1.6") goes into the field/DB.
                // Combined display "1.6 ±10%" will be enabled when explicitly requested.
                com.ocr.models.ToleranceResult tolResult = NumericExtractor.extractWithTolerance(text, anchors);
                if (tolResult != null && tolResult.hasTolerance()) {
                    LOGGER.info("Tolerance detected for '" + menuName + "': " + tolResult.toDisplayString()
                            + " — stored as nominal only: " + match.getValue());
                }
            }
        }

        // ━━━ Strategy 1.9: Japanese Parenthesized/Circled Selection ━━━
        // Japanese PCB specs (e.g. Shindegen) indicate the selected option by drawing a
        // circle around it: "(EXIST) NOTHING" means EXIST is selected.
        // OCR renders the circle as parentheses.  We scan for (EXIST), (YES), (有り) etc.
        // near the field anchor and map them to "Yes"/"No" accordingly.
        if (match == null && hasListValues && isYesNoList(rule.getListValues())) {
            Pattern japaneseSelected = Pattern.compile(
                "\\(\\s*(EXIST|YES|有|あり|有り|OK|REQUIRED|REQ|NEED)\\s*\\)",
                Pattern.CASE_INSENSITIVE
            );
            Pattern japaneseRejected = Pattern.compile(
                "\\(\\s*(NOTHING|NO|無|なし|無し|N\\.?A\\.?|NOT\\s+REQ)\\s*\\)",
                Pattern.CASE_INSENSITIVE
            );
            for (String anchor : rule.getKeywords()) {
                String upperAnchor = anchor.toUpperCase();
                // Find the anchor in the text, then scan the same line
                String[] lines2 = text.split("\\n");
                int off2 = 0;
                for (String lineText2 : lines2) {
                    if (lineText2.toUpperCase().contains(upperAnchor)) {
                        Matcher jm = japaneseSelected.matcher(lineText2);
                        if (jm.find()) {
                            // "(EXIST)" on the same line as the anchor → Yes
                            match = new ExtractionMatch("Yes", off2 + jm.start(), off2 + jm.end());
                            confidence = 0.90;
                            LOGGER.info("Japanese circled selection: '(EXIST)' near '" + anchor + "' → Yes");
                            break;
                        }
                        Matcher jmN = japaneseRejected.matcher(lineText2);
                        if (jmN.find()) {
                            // "(NOTHING)" on the same line and NO positive marker → No
                            // But only if no positive indicator on the same line
                            Matcher jmPos = japaneseSelected.matcher(lineText2);
                            if (!jmPos.find()) {
                                match = new ExtractionMatch("No", off2 + jmN.start(), off2 + jmN.end());
                                confidence = 0.88;
                                LOGGER.info("Japanese circled selection: '(NOTHING)' near '" + anchor + "' → No");
                                break;
                            }
                        }
                    }
                    off2 += lineText2.length() + 1;
                }
                if (match != null) break;
            }
        }

        // ━━━ Strategy 2: Yes/No Fields — "REQUIRED" / "NOT REQUIRED" Detection ━━━
        if (match == null && hasListValues && isYesNoList(rule.getListValues())) {
            // First, try the REQUIRED/NOT REQUIRED detection
            match = extractYesNoFromRequired(text, rule);
            if (match != null && !match.isEmpty()) {
                confidence = 0.88;
            }

            // Then try checkbox detection — scan LINE BY LINE so only the ticked
            // checkbox on each line is evaluated (Bug fix: previously passed full
            // text which caused all options near any 'V' to be selected).
            if (match == null) {
                String[] textLines = text.split("\n");
                int lineOff = 0;
                outer:
                for (String lineText : textLines) {
                    ExtractionMatch cbMatch = CheckboxDetector.detectCheckedOption(lineText, rule.getListValues());
                    if (cbMatch != null && !cbMatch.isEmpty()) {
                        match = new ExtractionMatch(
                            cbMatch.getValue(),
                            lineOff + cbMatch.getStartIndex(),
                            lineOff + cbMatch.getEndIndex()
                        );
                        confidence = 0.85;
                        break outer;
                    }
                    lineOff += lineText.length() + 1;
                }
            }

            // Then try context window per keyword
            if (match == null) {
                for (String anchor : rule.getKeywords()) {
                    match = ContextWindowMatcher.extractFromWindow(text, anchor, rule.getListValues());
                    if (match != null && !match.isEmpty()) {
                        confidence = 0.8;
                        break;
                    }
                }
            }

            // Also scan note lines for Yes/No fields
            if (match == null && !noteLines.isEmpty()) {
                match = extractYesNoFromNotes(text, noteLines, rule);
                if (match != null && !match.isEmpty()) {
                    confidence = 0.82;
                }
            }
        }

        // ━━━ Strategy 2.5: Implicit Feature Presence (Peelable, Carbon, etc.) ━━━
        // NOTE: Scoring is handled below as a DDL field now — NOT here.
        //
        // CRITICAL GUARD: Do NOT run implicit presence for Yes/No DDL fields!
        //
        // Fields like Peelable Solder Mask and Carbon Print are presented as
        // CHECKBOX ROWS in the PDF.  Their label text (e.g. "Peelable solder mask")
        // appears in the document whether the box is ticked OR unticked.
        // Without this guard, implicit presence would find the keyword and return
        // "Yes" even when the checkbox is clearly empty (□), because it only checks
        // that the keyword EXISTS somewhere in the text, not that it is ticked.
        //
        // For Yes/No fields the ONLY valid signal is:
        //   • a tick mark (V) found by Strategy 2 (CheckboxDetector)
        //   • or an explicit "REQUIRED" / "NOT REQUIRED" phrase (Strategy 2 extractYesNoFromRequired)
        // If neither is found, the result MUST be "not found", not an assumed "Yes".
        if (match == null
                && isImplicitPresenceField(rule.getMenuName())
                && !rule.getMenuName().toUpperCase().contains("SCORING")
                && !(hasListValues && isYesNoList(rule.getListValues()))) {
            match = extractImplicitPresence(text, rule);
            if (match != null && !match.isEmpty()) {
                confidence = 0.81;
            }
        }


        // ━━━ Strategy 3: Dropdown Lists (DDL) with specific options ━━━
        // Independent of Strategy 2.5 — must be a standalone if, not else-if,
        // so that fields that were guarded OUT of Strategy 2.5 can still
        // reach Strategy 3 if they are non-YesNo DDL fields.
        if (match == null && hasListValues && !isYesNoList(rule.getListValues())) {
            // For PTH/NPTH, look globally
            if (rule.getMenuName().contains("PTH or NPTH")) {
                // Prioritize PTH if both are in the document
                java.util.List<String> sortedOptions = new java.util.ArrayList<>(rule.getListValues());
                sortedOptions.sort((a, b) -> {
                    if (a.equalsIgnoreCase("PTH")) return -1;
                    if (b.equalsIgnoreCase("PTH")) return 1;
                    return 0;
                });
                
                for (String option : sortedOptions) {
                    WordBoundaryMatcher.MatchResult wholeWord = WordBoundaryMatcher.findWholeWord(text.toUpperCase(), option.toUpperCase());
                    if (wholeWord != null) {
                         match = new ExtractionMatch(option, wholeWord.start, wholeWord.end);
                         confidence = 0.95;
                         break;
                    }
                }
            } else if (!isCheckboxStyleDdlField(rule.getMenuName())) {
                // Non-checkbox DDL fields: scan anchors with ContextWindowMatcher
                for (String anchor : rule.getKeywords()) {
                    java.util.List<String> optionsWithSynonyms = new java.util.ArrayList<>(rule.getListValues());
                    if (rule.getMenuName().contains("Final Finish Type")) {
                        if (optionsWithSynonyms.contains("LFHAL") || optionsWithSynonyms.contains("LFHASL")) {
                            // Without hyphen variants (ValueNormalizer section 1.5 maps these → LFHAL)
                            optionsWithSynonyms.add("HAL LEAD FREE");
                            optionsWithSynonyms.add("LEAD FREE HAL");
                            optionsWithSynonyms.add("HASL LEAD FREE");
                            optionsWithSynonyms.add("LEAD FREE HASL");
                            optionsWithSynonyms.add("LF HAL");
                            optionsWithSynonyms.add("HAT LEAD FREE");
                            optionsWithSynonyms.add("HAT. LEAD FREE");
                            // Hyphenated variants — PDFs often use "Lead-Free HAL" with a hyphen
                            optionsWithSynonyms.add("LEAD-FREE HAL");
                            optionsWithSynonyms.add("LEAD-FREE HASL");
                            optionsWithSynonyms.add("LF-HAL");
                        }
                    }
                    // V-Cut / V CUT / VCUT are synonyms for V-Scoring in the Scoring field
                    if (rule.getMenuName().toUpperCase().contains("SCORING")) {
                        optionsWithSynonyms.add("V-CUT");
                        optionsWithSynonyms.add("V CUT");
                        optionsWithSynonyms.add("VCUT");
                        optionsWithSynonyms.add("V-SCORE");
                        optionsWithSynonyms.add("V SCORE");
                        optionsWithSynonyms.add("VSCORE");
                    }
                    // SM Plugging synonyms — the PDF may render it in various OCR forms.
                    // Also add PLUGGED VIA / PLUGGED VIAS so the drill-table note is picked up.
                    if (rule.getMenuName().toUpperCase().contains("VIA FILLING")) {
                        optionsWithSynonyms.add("SM PLUGGING");
                        optionsWithSynonyms.add("SOLDER MASK PLUGGING");
                        optionsWithSynonyms.add("SM PLUG");
                        optionsWithSynonyms.add("S M PLUGGING");
                        optionsWithSynonyms.add("SMPLUG");
                        optionsWithSynonyms.add("VIA PLUG");
                        optionsWithSynonyms.add("VIA FILL");
                        optionsWithSynonyms.add("RESIN FILL");
                        optionsWithSynonyms.add("TENTED VIA");
                        optionsWithSynonyms.add("PLUGGED VIA");
                        optionsWithSynonyms.add("PLUGGED VIAS");
                        optionsWithSynonyms.add("PLUGGED");
                    }

                    // ── Longest-match-first sort ──────────────────────────────────────────
                    // Sort options BEFORE passing to ContextWindowMatcher so that longer,
                    // more specific strings (e.g. "LEAD FREE HAL") are tried before shorter
                    // substrings (e.g. "HAL"). ContextWindowMatcher returns on the first hit,
                    // so without this sort "HAL" wins even when "LEAD-FREE HAL" is in the text.
                    optionsWithSynonyms.sort((a, b) -> Integer.compare(b.length(), a.length()));

                    match = ContextWindowMatcher.extractFromWindow(text, anchor, optionsWithSynonyms);
                    if (match != null && !match.isEmpty()) {
                        // --- Post-match synonym resolution for Final Finish Type ---
                        // When a synonym like "LEAD-FREE HAL" or "LEAD FREE HAL" is matched,
                        // the raw value must be mapped to the canonical DDL option (LFHAL / LFHASL)
                        // BEFORE ValueNormalizer runs, otherwise "HAL" wins as a substring match.
                        if (rule.getMenuName().contains("Final Finish Type")) {
                            String mv = match.getValue().toUpperCase().trim();
                            boolean isLfhalSynonym =
                                mv.contains("LEAD FREE HAL") || mv.contains("LEAD-FREE HAL")
                                || mv.contains("HAL LEAD FREE") || mv.contains("LEAD FREE HASL")
                                || mv.contains("LEAD-FREE HASL") || mv.contains("HASL LEAD FREE")
                                || mv.equals("LF HAL") || mv.equals("LF-HAL")
                                || mv.contains("HAT LEAD FREE") || mv.contains("HAT. LEAD FREE");
                            if (isLfhalSynonym) {
                                // Find the LFHAL/LFHASL option in the allowed list
                                String lfhalOption = null;
                                for (String opt : rule.getListValues()) {
                                    if (opt.equalsIgnoreCase("LFHAL") || opt.equalsIgnoreCase("LFHASL")
                                            || opt.equalsIgnoreCase("HAL LEAD FREE")) {
                                        lfhalOption = opt;
                                        break;
                                    }
                                }
                                if (lfhalOption != null) {
                                    LOGGER.info("Final Finish synonym '" + match.getValue()
                                            + "' resolved to canonical option '" + lfhalOption + "'");
                                    match = new ExtractionMatch(lfhalOption, match.getStartIndex(), match.getEndIndex());
                                }
                            }
                        }
                        confidence = 0.9;
                        break;
                    }
                }
            } // end else if (!isCheckboxStyleDdlField)

            // ━━━ Strategy 3b: Checkbox-scan (Scoring / Via Filling) ━━━
            // Runs OUTSIDE the else-if above so it always fires for checkbox-style DDL fields.
            if (match == null && isCheckboxStyleDdlField(rule.getMenuName())) {
                java.util.List<String> optionsForCheckbox = new java.util.ArrayList<>(rule.getListValues());
                if (rule.getMenuName().toUpperCase().contains("VIA FILLING")) {
                    optionsForCheckbox.add("SM PLUGGING");
                    optionsForCheckbox.add("SOLDER MASK PLUGGING");
                    optionsForCheckbox.add("SM PLUG");
                    optionsForCheckbox.add("VIA PLUG");
                    optionsForCheckbox.add("VIA FILL");
                    optionsForCheckbox.add("RESIN FILL");
                    optionsForCheckbox.add("TENTED VIA");
                    optionsForCheckbox.add("SMALL PLUGGING");
                    optionsForCheckbox.add("PLUGGED VIA");
                    optionsForCheckbox.add("PLUGGED VIAS");
                }
                if (rule.getMenuName().toUpperCase().contains("SCORING")) {
                    optionsForCheckbox.add("V-CUT");
                    optionsForCheckbox.add("V CUT");
                    optionsForCheckbox.add("VCUT");
                    optionsForCheckbox.add("V-SCORE");
                    optionsForCheckbox.add("V SCORE");
                    optionsForCheckbox.add("VSCORE");
                    // Remove NA/N/A — only look for positive scoring methods (V-Scoring, Jump, Both).
                    // Without this, a random standalone V near the text "NA" on any document
                    // line causes CheckboxDetector to return NA as the selected option.
                    optionsForCheckbox.removeIf(opt ->
                        opt.equalsIgnoreCase("NA") ||
                        opt.equalsIgnoreCase("N/A") ||
                        opt.equalsIgnoreCase("N.A.") ||
                        opt.equalsIgnoreCase("NOT APPLICABLE"));
                }
                String[] cbLines = text.split("\\n");
                int cbLineOffset = 0;
                for (String lineText : cbLines) {
                    ExtractionMatch cbMatch = CheckboxDetector.detectCheckedOption(lineText, optionsForCheckbox);
                    if (cbMatch != null && !cbMatch.isEmpty()) {
                        match = new ExtractionMatch(
                            cbMatch.getValue(),
                            cbLineOffset + cbMatch.getStartIndex(),
                            cbLineOffset + cbMatch.getEndIndex()
                        );
                        confidence = 0.85;
                        LOGGER.info("Checkbox-scan DDL match for '" + rule.getMenuName()
                                + "': '" + cbMatch.getValue() + "'");
                        break;
                    }
                    cbLineOffset += lineText.length() + 1;
                }
            }

            // ━━━ Strategy 3c: Global regex scan for Via Filling ━━━
            // Catches "Solder mask plugging", "plugged vias" etc. anywhere in the document
            // even when there is no "Via Filling" anchor label nearby.
            if (match == null && rule.getMenuName().toUpperCase().contains("VIA FILLING")) {
                java.util.regex.Pattern viaPlugRegex = java.util.regex.Pattern.compile(
                    "\\b(" +
                    "plug(?:ged)?\\s+via(?:s)?" +
                    "|via(?:s)?\\s+plug(?:ged)?" +
                    "|via\\s+plug(?:ging)?" +
                    "|sm\\s*plug(?:ging|ged)?" +
                    "|solder\\s*mask\\s*plug(?:ging|ged)?" +
                    "|small\\s*plugging" +
                    "|epoxy\\s+fill(?:ed|ing)?" +
                    "|resin\\s+fill(?:ed|ing)?" +
                    "|tented\\s+via(?:s)?" +
                    "|via\\s+fill(?:ing|ed)?" +
                    "|plugged" +
                    ")\\b",
                    java.util.regex.Pattern.CASE_INSENSITIVE
                );
                java.util.regex.Matcher vm = viaPlugRegex.matcher(text);
                if (vm.find()) {
                    String found = vm.group(1).trim();
                    match = new ExtractionMatch(found, vm.start(1), vm.end(1));
                    confidence = 0.80;
                    LOGGER.info("Via Filling regex scan found: '" + found + "'");
                }
            }

            // Fallback for DDLs: If all exact option matching fails due to severe OCR typos,
            // extract the free text next to the anchor and let the semantic normalizer fix it.
            // NOTE: This runs AFTER Strategy 3b so checkbox-table DDL fields are not
            // hijacked by free-text before the tick-mark scan gets a chance.
            //
            // CRITICAL GUARD: Do NOT run free-text fallback for checkbox-style DDL fields
            // (Scoring, Via Filling).  For these fields only a tick mark is valid evidence —
            // the option LABELS appear in the document whether ticked or not.  Without this
            // guard the extractor finds e.g. "V-Scoring Ch. 7.9" next to the SCORING anchor
            // and returns it as selected even when the checkbox is clearly EMPTY (\u25a1).
            if (match == null && !isCheckboxStyleDdlField(rule.getMenuName())) {
                String[] anchors = rule.getKeywords().toArray(new String[0]);
                ExtractionMatch freeMatch = ContextWindowMatcher.extractFreeText(text, true, anchors);
                if (freeMatch != null) {
                    String val = freeMatch.getValue().toUpperCase();

                    // Special case: if the field has an "NA" option, and the text says "NO", map it explicitly
                    String naOption = findNaOption(rule.getListValues());
                    if (naOption != null && (val.equals("NO") || val.equals("NONE") || val.equals("N/A") || val.equals("NOT"))) {
                        match = new ExtractionMatch(naOption, freeMatch.getStartIndex(), freeMatch.getEndIndex());
                        confidence = 0.85;
                    } else {
                        // Otherwise, just use the free text and let ValueNormalizer use Dice Bigrams to fix typos
                        match = freeMatch;
                        confidence = 0.70; // lower confidence for fuzzy fallback
                    }
                }
            }
        }

        // ━━━ Strategy 4: Free-text fields (AN) ━━━
        else if (match == null && !isColorField(rule.getMenuName()) && !type.toLowerCase().contains("numeric")) {
            String[] anchors = rule.getKeywords().toArray(new String[0]);
            match = ContextWindowMatcher.extractFreeText(text, false, anchors);
            if (match != null && !match.isEmpty()) {
                confidence = 0.75;
            }
        }

        // ━━━ Final normalization and creation ━━━
        if (match != null && !match.isEmpty()) {
            String extractedValue = match.getValue();
            
            // Fix OCR typos in color fields
            if (isColorField(rule.getMenuName())) {
                extractedValue = fixColorTypos(extractedValue.toUpperCase());
            }
            ExtractedField ef;
            String normalized;
            if (hasListValues) {
                normalized = ValueNormalizer.normalizeToAllowedList(extractedValue, rule.getListValues());
                // Implicit presence detection emits "Yes"/"No". If the DDL list doesn't explicitly
                // contain those strings (e.g. list is [NA, V-Scoring, Jump-Scoring, Both]),
                // the normalizer returns null and the result is discarded. We must preserve them.
                if (normalized == null && (extractedValue.equalsIgnoreCase("Yes") || extractedValue.equalsIgnoreCase("No"))) {
                    normalized = extractedValue; // keep as-is
                }
                if (normalized == null) {
                    return null; // The extracted text was garbage and couldn't be normalized to a valid DDL option
                }
                ef = new ExtractedField(rule.getMenuName(), normalized, confidence);
            } else {
                normalized = extractedValue.toUpperCase();
                ef = new ExtractedField(rule.getMenuName(), normalized, confidence);
            }
            
            // EXACT position in the raw text so the UI can highlight it perfectly
            ef.setStartIndex(match.getStartIndex());
            ef.setEndIndex(match.getEndIndex());
            
            return ef;
        }



        return null;
    }

    // ━━━ Inline Pattern Extractors ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Extract Solder Mask color using inline patterns.
     * Handles: "SOLDER MASK (GREEN)", "SM GREEN", "SOLDER MASK COLOR: GREEN"
     */
    private ExtractionMatch extractSmColor(String text) {
        return trySmColorPattern(text);
    }

    private ExtractionMatch trySmColorPattern(String text) {
        String upper = text.toUpperCase();

        // Pattern 1: SM_COLOR_PATTERN — handles colon/newline separators
        Matcher m = SM_COLOR_PATTERN.matcher(upper);
        if (m.find()) {
            String color = m.group(1).trim();
            LOGGER.info("SM Color inline pattern match: '" + color + "'");
            return new ExtractionMatch(color, m.start(1), m.end(1));
        }

        // Pattern 2: Reverse inline ("GREEN SOLDER MASK")
        Matcher mr = SM_COLOR_REVERSE.matcher(upper);
        if (mr.find()) {
            String color = mr.group(1).trim();
            LOGGER.info("SM Color reverse pattern match: '" + color + "'");
            return new ExtractionMatch(color, mr.start(1), mr.end(1));
        }

        // Pattern 3: Explicitly hunt for any known color on the same/next line
        //            after any SM anchor — catches table-cell formats.
        //            "MASKING" and "MAKING" (OCR artifact for MASKING) also included
        //            so notes like "MASKING = BLACK" and "MAKING = BLACK" are caught.
        // Line-scan: anchor → color on same or next line.
        // "SOLDER RESIST" is the Shindegen Japanese PCB format equivalent of "SOLDER MASK".
        // The color appears on the same line: "SOLDER RESIST  (EXIST)  NOTHING  (BOTH SIDE, GREEN)"
        ExtractionMatch lineResult = scanLinesForColor(
            text,
            new String[]{"SOLDER MASK", "SOLDER MAST", "SOLDER MASH", "SOLDERMASK",
                         "SOLDER RESIST",   // ← Shindegen format label
                         "SM COLOR", "SM COLOUR",
                         "MASK COLOR", "MASK COLOUR", "MAST COLOR", "MASH COLOR",
                         "MASKING", "MAKING"},
            false // SM colors only
        );
        if (lineResult != null) {
            LOGGER.info("SM Color line-scan match: '" + lineResult.getValue() + "'");
            return lineResult;
        }

        return null;
    }

    /**
     * Extract Legend color using inline patterns.
     * Handles: "LP IN WHITE", "LEGEND PRINTING WHITE", "SILKSCREEN COLOR: WHITE"
     */
    private ExtractionMatch extractLegendColor(String text) {
        // Try LP pattern first (most specific)
        ExtractionMatch result = extractLegendColorFromLP(text);
        if (result != null) return result;

        // Try standard legend patterns
        return tryLegendColorPattern(text);
    }

    /**
     * Specifically looks for LP abbreviation + color patterns.
     */
    private ExtractionMatch extractLegendColorFromLP(String text) {
        // "LP IN WHITE COLOUR" or "LP: WHITE" or "LP WHITE"
        Pattern lpColor = Pattern.compile(
            "\\bLP\\b\\s+(?:IN\\s+|COLOR\\s*[:=]?\\s*|COLOUR\\s*[:=]?\\s*)?(" + 
            buildColorAlternation() + ")",
            Pattern.CASE_INSENSITIVE
        );
        
        Matcher m = lpColor.matcher(text.toUpperCase());
        if (m.find()) {
            String color = m.group(1).trim();
            LOGGER.info("Legend Color LP pattern match: '" + color + "'");
            return new ExtractionMatch(color, m.start(1), m.end(1));
        }

        return null;
    }

    private ExtractionMatch tryLegendColorPattern(String text) {
        String upper = text.toUpperCase();

        // "LEGEND PRINTING IN WHITE" or "SILKSCREEN COLOR: WHITE"
        Matcher m = LEGEND_COLOR_PATTERN.matcher(upper);
        if (m.find()) {
            String color = m.group(1).trim();
            LOGGER.info("Legend Color pattern match: '" + color + "'");
            return new ExtractionMatch(color, m.start(1), m.end(1));
        }

        // Reverse: "WHITE LEGEND" or "WHITE SILKSCREEN"
        Matcher mr = LEGEND_COLOR_REVERSE.matcher(upper);
        if (mr.find()) {
            String color = mr.group(1).trim();
            LOGGER.info("Legend Color reverse pattern match: '" + color + "'");
            return new ExtractionMatch(color, mr.start(1), mr.end(1));
        }

        // Line-scan: look for a color on the same/next line as an LP/legend anchor
        // Line-scan: anchor → color on same or next line.
        // "SYMBOL MARK" is the Shindegen Japanese PCB format equivalent of silkscreen/legend.
        // Format: "SYMBOL MARK  (EXIST)  NOTHING  (BOTH SIDE, WHITE)"
        ExtractionMatch lineResult = scanLinesForColor(
            text,
            new String[]{"LEGEND PRINTING", "LEGEND PRINT", "LEGEND COLOR",
                         "SILKSCREEN", "SILK SCREEN", "LP COLOR", "LP COLOUR",
                         "LEGEND COLOUR",
                         "SYMBOL MARK"},  // ← Shindegen format label for silkscreen
            true // legend context
        );
        if (lineResult != null) {
            LOGGER.info("Legend Color line-scan match: '" + lineResult.getValue() + "'");
            return lineResult;
        }

        return null;
    }

    // ━━━ Line-scan color extractor ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Scans each line of {@code text} for any of the given anchors, then looks
     * for a known PCB color on that line OR the immediately following line.
     * This catches table / multi-column layouts where label and value are
     * PDFBox-extracted on separate lines.
     *
     * @param text    the full raw document text
     * @param anchors label fragments to search for
     * @param forLegend if true only returns non-SM-context colors (minor guard)
     */
    private ExtractionMatch scanLinesForColor(String text, String[] anchors, boolean forLegend) {
        List<String> lines = new ArrayList<>();
        List<Integer> offsets = new ArrayList<>();
        
        // Custom split that preserves absolute offsets in the original string!
        int offset = 0;
        while (offset < text.length()) {
            int nextNewline = text.indexOf('\n', offset);
            String line;
            if (nextNewline == -1) {
                line = text.substring(offset);
                lines.add(line);
                offsets.add(offset);
                break;
            } else {
                int lineEnd = nextNewline;
                if (nextNewline > offset && text.charAt(nextNewline - 1) == '\r') {
                    lineEnd = nextNewline - 1;
                }
                lines.add(text.substring(offset, lineEnd));
                offsets.add(offset);
                offset = nextNewline + 1;
            }
        }

        for (int i = 0; i < lines.size(); i++) {
            String lineUpper = lines.get(i).toUpperCase();
            for (String anchor : anchors) {
                if (lineUpper.contains(anchor.toUpperCase())) {
                    // Try the current line first, then the next
                    for (int delta = 0; delta <= 1 && (i + delta) < lines.size(); delta++) {
                        String scanLine = lines.get(i + delta).toUpperCase();
                        int lineOffset = offsets.get(i + delta);
                        ExtractionMatch colorMatch = findColorInString(scanLine, lineOffset);
                        if (colorMatch != null) {
                            return colorMatch;
                        }
                    }
                    break; // anchor found on this line; move to next line
                }
            }
        }
        return null;
    }

    /** Find the first known PCB color token within a single string. */
    private ExtractionMatch findColorInString(String upper, int lineOffset) {
        Pattern colorPat = Pattern.compile(
            "\\b(" + buildColorAlternation() + ")\\b",
            Pattern.CASE_INSENSITIVE
        );
        Matcher m = colorPat.matcher(upper);
        if (m.find()) {
            // Adds the line offset, resulting in perfect UI highlight accuracy against raw text!
            return new ExtractionMatch(m.group(1).trim(), m.start(1) + lineOffset, m.end(1) + lineOffset);
        }
        return null;
    }

    // ━━━ Yes/No Detection Strategies ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * Detect Yes/No values from "REQUIRED" / "NOT REQUIRED" / "N/A" patterns
     * ONLY if they are very close to the anchor, strictly paired.
     */
    private ExtractionMatch extractYesNoFromRequired(String text, ExtractionRule rule) {
        String upper = text.toUpperCase();
        
        for (String keyword : rule.getKeywords()) {
            String kwUpper = keyword.toUpperCase();
            int idx = upper.indexOf(kwUpper);
            if (idx < 0) continue;

            // Look in a very strictly bounded 40-char window AFTER the keyword
            int windowStart = idx;
            int windowEnd = Math.min(idx + kwUpper.length() + 40, upper.length());
            String window = upper.substring(windowStart, windowEnd);

            // Stricter negative pattern check
            if (containsStrictNegative(window)) {
                LOGGER.info("Yes/No detection: '" + keyword + "' → No (negative pattern)");
                return new ExtractionMatch("No", idx, idx + kwUpper.length());
            }

            // Stricter positive pattern check
            if (containsStrictPositive(window)) {
                LOGGER.info("Yes/No detection: '" + keyword + "' → Yes (positive pattern)");
                return new ExtractionMatch("Yes", idx, idx + kwUpper.length());
            }
        }

        return null;
    }

    /**
     * Scan note lines for Yes/No field mentions.
     */
    private ExtractionMatch extractYesNoFromNotes(String text, List<String> noteLines, ExtractionRule rule) {
        for (String noteLine : noteLines) {
            String upper = noteLine.toUpperCase();
            
            for (String keyword : rule.getKeywords()) {
                String kwUpper = keyword.toUpperCase();
                // Ensure it matched the actual word, not a substring
                if (upper.contains(kwUpper)) {
                    int idx = text.indexOf(noteLine);
                    if (idx < 0) idx = 0;

                    if (containsStrictNegative(upper)) {
                        return new ExtractionMatch("No", idx, idx + noteLine.length());
                    }
                    
                    // If a note line explicitly discusses the feature (e.g. "Registration of peelable mask to be 0.1mm")
                    // we inherently assume it is required, otherwise they wouldn't give specs for it.
                    return new ExtractionMatch("Yes", idx, idx + noteLine.length());
                }
            }
        }
        return null;
    }

    private boolean containsStrictNegative(String text) {
        String[] negatives = {
            "NOT REQUIRED", "NOT REQ", "NOT NEEDED", "NOT APPLICABLE", "NON APPLICABLE",
            "N/A", "NOT NECESSARY", "EXCLUDED"
        };
        // Notice we REMOVED generic "NO" because it triggers heavily on random sentences
        // like "NO exposed copper" or "NO other modifications" which causes false negatives!
        for (String neg : negatives) {
            if (text.contains(neg)) return true;
        }
        return false;
    }

    private boolean containsStrictPositive(String text) {
        String[] positives = {
            " IS REQUIRED", " ARE REQUIRED", " SHALL BE", " MUST BE", " MUST HAVE",
            " TO BE DONE", " MANDATORY"
        };
        for (String pos : positives) {
            if (text.contains(pos)) return true;
        }
        return false;
    }

    private boolean isImplicitPresenceField(String menuName) {
        String upper = menuName.toUpperCase();
        return upper.contains("SCORING") || 
               upper.contains("PEELABLE") || 
               upper.contains("CARBON") || 
               upper.contains("IMPEDANCE") || 
               upper.contains("VIA-IN-PAD") || 
               upper.contains("VIA IN PAD") ||
               upper.contains("EDGE PLATING") || 
               upper.contains("UL LOGO");
    }

    private ExtractionMatch extractImplicitPresence(String text, ExtractionRule rule) {
        String upper = text.toUpperCase();
        boolean isEdgePlating = rule.getMenuName().toUpperCase().contains("EDGE PLATING");

        for (String keyword : rule.getKeywords()) {
            String kwUpper = keyword.toUpperCase();

            // ── Guard: "EDGE CONNECTOR" is NOT "EDGE PLATING" ──
            // Skip keywords that are about edge connectors — those don't imply edge plating.
            if (isEdgePlating && (kwUpper.equals("EDGE CONNECTOR") || kwUpper.equals("EDGE CONNECTOR PLATING"))) {
                // Only match this keyword if it actually appears with a plating-related word nearby
                int edgeIdx = upper.indexOf(kwUpper);
                if (edgeIdx >= 0) {
                    int winEnd = Math.min(edgeIdx + kwUpper.length() + 50, upper.length());
                    String after = upper.substring(edgeIdx + kwUpper.length(), winEnd);
                    if (!after.contains("PLAT")) {
                        // "Edge connector" without "plating" nearby — skip
                        continue;
                    }
                }
            }

            int idx = upper.indexOf(kwUpper);
            if (idx >= 0) {
                // Found the feature mentioned. Let's make sure it's not a negative context.
                int windowStart = Math.max(0, idx - 40);
                int windowEnd = Math.min(idx + kwUpper.length() + 40, upper.length());
                String window = upper.substring(windowStart, windowEnd);
                
                if (containsStrictNegative(window)) {
                    return new ExtractionMatch("No", idx, idx + kwUpper.length());
                }
                
                // Return Yes if found, as mentioning these specific features implies they are required
                String retVal = "Yes";
                
                LOGGER.info("Implicit presence detection: '" + keyword + "' → " + retVal);
                return new ExtractionMatch(retVal, idx, idx + kwUpper.length());
            }
        }
        return null;
    }

    /**
     * Detect "LEGEND ON BOTH SIDE" / "WITH LEGEND ON BOTH SIDES" patterns.
     * Returns the color found nearby, or "BOTH" as a marker so that
     * both Legend Color CS and SS fields get populated.
     */
    private ExtractionMatch extractLegendBothSide(String text) {
        String upper = text.toUpperCase();
        // Match: "LEGEND ON BOTH SIDE(S)" or "WITH LEGEND ON BOTH SIDE(S)"
        Pattern bothPattern = Pattern.compile(
            "(?i)(?:WITH\\s+)?LEGEND\\s+(?:PRINT(?:ING)?\\s+)?(?:ON\\s+)?BOTH\\s+SIDE[S]?"
        );
        Matcher m = bothPattern.matcher(upper);
        if (m.find()) {
            int regionStart = m.start();
            int regionEnd = Math.min(m.end() + 100, upper.length());
            String region = upper.substring(regionStart, regionEnd);
            // First: look on the same line as the LEGEND match (after the match)
            ExtractionMatch colorMatch = findColorInString(region, regionStart);
            if (colorMatch != null) {
                return colorMatch;
            }
            // Second: look on the SAME line as the LEGEND match, but BEFORE the match
            // (handles "WITH WHITE LEGEND ON BOTH SIDE" where WHITE precedes LEGEND)
            int sameLineStart = upper.lastIndexOf('\n', regionStart);
            if (sameLineStart < 0) sameLineStart = 0; else sameLineStart += 1;
            // Only scan from the start of the same line up to (and including) the region
            String sameLine = upper.substring(sameLineStart, regionEnd);
            colorMatch = findColorInString(sameLine, sameLineStart);
            if (colorMatch != null) {
                // Make sure we are not picking up a color from an SM/MASK context on the same line
                String beforeColor = sameLine.substring(0, colorMatch.getStartIndex() - sameLineStart);
                if (!beforeColor.contains("SOLDER") && !beforeColor.contains("MASK") && !beforeColor.contains("SM ")) {
                    return colorMatch;
                }
            }
            // Third: scan the immediately preceding line only (no further back)
            int prevLineEnd = sameLineStart > 0 ? sameLineStart - 1 : 0;
            int prevLineStart = upper.lastIndexOf('\n', prevLineEnd - 1);
            if (prevLineStart < 0) prevLineStart = 0; else prevLineStart += 1;
            String prevLine = upper.substring(prevLineStart, prevLineEnd);
            // Only use previous line's color if it is NOT in an SM/MASK context
            if (!prevLine.contains("SOLDER") && !prevLine.contains("MASK") && !prevLine.contains("SM ")) {
                colorMatch = findColorInString(prevLine, prevLineStart);
                if (colorMatch != null) {
                    return colorMatch;
                }
            }
        }
        return null;
    }

    // ━━━ Utility Methods ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    private boolean isYesNoList(List<String> list) {
        if (list == null || list.size() != 2) return false;
        String val1 = list.get(0).toUpperCase().trim();
        String val2 = list.get(1).toUpperCase().trim();
        return (val1.equals("YES") && val2.equals("NO")) || (val1.equals("NO") && val2.equals("YES"));
    }

    private String findNaOption(List<String> list) {
        if (list == null) return null;
        for (String opt : list) {
             String upper = opt.toUpperCase().trim();
             if (upper.equals("NA") || upper.equals("N/A") || upper.equals("NONE") || upper.equals("NOT APPLICABLE")) {
                 return opt; 
             }
        }
        return null;
    }

    private boolean isColorField(String menuName) {
        String upper = menuName.toUpperCase();
        return upper.contains("SM COLOR") || upper.contains("LEGEND COLOR");
    }

    /**
     * Returns true for DDL fields that are rendered as a checkbox table in the PDF
     * (i.e. the selected option sits beside a tick mark, not after a colon/label).
     *
     * <p>These fields need Strategy 3b (line-by-line CheckboxDetector scan) in
     * addition to the standard ContextWindowMatcher approach.</p>
     */
    private boolean isCheckboxStyleDdlField(String menuName) {
        String upper = menuName.toUpperCase();
        // Fields presented as checkbox-table rows in the PDF spec sheet.
        // For these fields ContextWindowMatcher is skipped; only CheckboxDetector
        // (tick-mark scan) determines the value.  This prevents unchecked option
        // labels from being falsely selected by proximity text matching.
        return upper.contains("VIA FILLING")
            || upper.contains("SCORING");  // Scoring checkbox row: V-Scoring, Jump-Scoring, etc.
    }


    private String fixColorTypos(String color) {
        if (color == null) return null;
        color = color.replace("ELUE", "BLUE").replace("8LUE", "BLUE");
        color = color.replace("GPEEN", "GREEN").replace("CREEN", "GREEN");
        color = color.replace("ELACK", "BLACK").replace("8LACK", "BLACK");
        color = color.replace("WH1TE", "WHITE").replace("WH]TE", "WHITE").replace("VVHITE", "WHITE");
        return color;
    }

    /**
     * Build a regex alternation of all known PCB colors.
     * Longer colors first to ensure greedy match on "SKY BLUE" before "BLUE",
     * and the generated alternation uses flexible \\s+ so multi-word colours
     * still match even if the PDF extracted extra whitespace.
     */
    private static String buildColorAlternation() {
        // Sort by length descending so longer patterns match first
        String[] sorted = PCB_COLORS.clone();
        java.util.Arrays.sort(sorted, (a, b) -> Integer.compare(b.length(), a.length()));
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sorted.length; i++) {
            if (i > 0) sb.append("|");
            // Replace spaces in multi-word colour names with \s+ to handle
            // extra whitespace that PDFBox or Tesseract may inject between words.
            String flex = sorted[i].replace(" ", "\\\\s+");
            sb.append(flex);
        }
        return sb.toString();
    }
}
