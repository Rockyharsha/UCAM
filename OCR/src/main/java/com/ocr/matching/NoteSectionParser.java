package com.ocr.matching;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses and isolates the "NOTES" section from PCB manufacturing specification
 * sheets for targeted field extraction.
 *
 * <p>PCB spec sheets consistently have a NOTES section with numbered/bulleted
 * items that contain critical manufacturing parameters. For example:</p>
 * <pre>
 * NOTE :
 * 1. FREE FROM PANEL
 * 2. LP IN WHITE COLOUR
 * 3. SOLDER MASK (GREEN) REQUIRED.
 * 4. SHOULD BE FREE OF MASK TOUCHUP
 * </pre>
 *
 * <p>This parser:</p>
 * <ol>
 *   <li>Detects the NOTES block trigger</li>
 *   <li>Segments each note item as an independent mini-text</li>
 *   <li>Returns structured note lines for targeted field extraction</li>
 * </ol>
 */
public class NoteSectionParser {
    private static final Logger LOGGER = Logger.getLogger(NoteSectionParser.class.getName());

    /** Patterns that mark the start of a NOTES section */
    private static final Pattern NOTES_START = Pattern.compile(
        "(?im)^\\s*(?:GENERAL\\s+)?NOTES?\\s*[:;.]?\\s*$" +
        "|(?im)^\\s*(?:GENERAL\\s+)?NOTES?\\s*[:;]" +
        "|(?im)^\\s*REMARKS?\\s*[:;.]?\\s*$" +
        "|(?im)\\bSPECIFICATION\\s*[:;]" +
        "|(?im)\\bINSTRUCTION\\s*[:;]"
    );

    /** Patterns that mark individual note items (numbered bullets, dashes, etc.) */
    private static final Pattern NOTE_ITEM = Pattern.compile(
        "(?m)^\\s*(?:" +
        "[0-9]{1,2}\\s*[.):\\-]" +      // "1." "2)" "3:" "4-"
        "|[a-zA-Z]\\s*[.):]" +           // "a." "b)" "c:"
        "|[•●○▪►\\-\\*]" +               // bullet markers
        "|[ivxIVX]{1,4}\\s*[.):]" +       // roman numerals
        "|\\d+\\s+" +                      // number followed by space (like "4 SOLDER MASK")
        ")\\s*(.+)"
    );

    /** 
     * Patterns that commonly end a NOTES section 
     * (next major section header, drawing border, etc.)
     */
    private static final Pattern NOTES_END = Pattern.compile(
        "(?im)^\\s*(?:REVISION|REV\\s|DRAWING|MATERIAL\\s+LIST|BILL\\s+OF|" +
        "APPROVED|CHECKED|DRAWN|SCALE|TOLERANCE|DIM|PAGE\\s+\\d|" +
        "={3,}|_{3,}|\\-{5,})\\s*"
    );

    /**
     * Extract all lines from the NOTES section(s) found in the text.
     *
     * @param text the full document text
     * @return list of individual note lines, empty if no NOTES section found
     */
    public static List<String> extractNoteLines(String text) {
        List<String> noteLines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return noteLines;
        }

        Matcher startMatcher = NOTES_START.matcher(text);
        while (startMatcher.find()) {
            int sectionStart = startMatcher.end();
            
            // Find where the notes section ends
            Matcher endMatcher = NOTES_END.matcher(text);
            int sectionEnd = text.length();
            if (endMatcher.find(sectionStart + 50)) { // Skip at least 50 chars after start
                sectionEnd = endMatcher.start();
            }
            
            // Also cap at a reasonable length (2000 chars max for a notes section)
            sectionEnd = Math.min(sectionEnd, sectionStart + 2000);

            String section = text.substring(sectionStart, sectionEnd);
            LOGGER.fine("Found NOTES section: " + section.length() + " chars at pos " + sectionStart);

            // Split into individual lines and process
            String[] lines = section.split("\\r?\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                
                // Strip leading numbers/bullets for cleaner matching
                String cleaned = cleanNoteLine(trimmed);
                if (cleaned.length() > 3) { // Skip very short fragments
                    noteLines.add(cleaned);
                }
            }
        }

        // If no formal NOTES section found, try to extract note-like lines from anywhere
        if (noteLines.isEmpty()) {
            noteLines = extractInlineNotes(text);
        }

        if (!noteLines.isEmpty()) {
            LOGGER.info("Extracted " + noteLines.size() + " note lines from document");
        }
        return noteLines;
    }

    /**
     * Extract note-like lines even when there's no explicit NOTES header.
     * Looks for numbered lines that contain PCB-relevant content.
     */
    private static List<String> extractInlineNotes(String text) {
        List<String> notes = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            
            String upper = trimmed.toUpperCase();
            
            // Check if this line contains PCB-relevant content
            boolean relevant = false;
            String[] relevantTerms = {
                "SOLDER MASK", "LEGEND", "LP ", "SM ", "THICKNESS",
                "FINISH", "HASL", "ENIG", "OSP", "COPPER", "FR4",
                "IMPEDANCE", "SCORING", "V-CUT", "VIA", "PEELABLE",
                "CARBON", "PRESS FIT", "EDGE PLAT", "UL ", "ROHS",
                "REQUIRED", "NOT REQUIRED", "N/A", "COLOUR", "COLOR",
                "WHITE", "GREEN", "BLACK", "RED", "BLUE", "YELLOW",
                "MASK", "SILKSCREEN", "PRINTING", "PLUGGING"
            };
            
            for (String term : relevantTerms) {
                if (upper.contains(term)) {
                    relevant = true;
                    break;
                }
            }

            if (relevant) {
                String cleaned = cleanNoteLine(trimmed);
                if (cleaned.length() > 5) {
                    notes.add(cleaned);
                }
            }
        }

        return notes;
    }

    /**
     * Clean a note line by stripping leading numbers, bullets, and common prefixes.
     */
    private static String cleanNoteLine(String line) {
        // Strip leading number/bullet markers
        String cleaned = line.replaceAll("^\\s*[0-9]{1,2}\\s*[.):\\-]\\s*", "");
        cleaned = cleaned.replaceAll("^\\s*[a-zA-Z]\\s*[.):]\\s*", "");
        cleaned = cleaned.replaceAll("^\\s*[•●○▪►\\-\\*]\\s*", "");
        return cleaned.trim();
    }

    /**
     * Combine note lines into a single searchable text block.
     * Useful for applying standard field matching on an isolated notes context.
     *
     * @param noteLines the list of extracted note lines
     * @return combined text with lines separated by newlines
     */
    public static String combineNoteLines(List<String> noteLines) {
        if (noteLines == null || noteLines.isEmpty()) {
            return "";
        }
        return String.join("\n", noteLines);
    }
}
