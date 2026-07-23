package com.ocr.dictionary;

import com.ocr.mapping.ExcelFieldLoader;
import com.ocr.models.ExtractionRule;
import com.ocr.models.FieldDefinition;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Utility tool to build a custom PCB frequency dictionary for SymSpell.
 * Scans Excel files, native PDFs, and web glossaries to learn PCB terminology.
 */
public class DictionaryBuilder {
    private static final Logger LOGGER = Logger.getLogger(DictionaryBuilder.class.getName());
    private static final Map<String, Long> dictionary = new HashMap<>();

    public static void main(String[] args) {
        LOGGER.info("Starting PCB Dictionary Builder...");
        
        // 1. Core Industry Dictionary (Base Terminology)
        addBaseTerms();

        // 2. Extract from Excel Configuration (Highest Priority)
        extractFromExcel("idcofields.xlsx");

        // 3. Extract from Native PDFs (Training Set)
        extractFromPdfs("src/main/resources/training_pdfs");

        // 4. Extract from Web Glossary
        extractFromWeb("https://en.wikipedia.org/wiki/Printed_circuit_board");

        // 5. Write to file
        writeDictionary("src/main/resources/pcb_frequency_dictionary.txt");
        
        LOGGER.info("Dictionary built successfully with " + dictionary.size() + " unique terms.");
    }

    private static void addWord(String word, long weight) {
        if (word == null) return;
        word = word.trim().toLowerCase();
        
        // Only add words with letters/numbers, no pure punctuation
        if (!word.matches(".*[a-z0-9].*")) return;
        
        // Strip leading/trailing punctuation but keep internal hyphens
        word = word.replaceAll("^[^a-z0-9]+", "").replaceAll("[^a-z0-9]+$", "");
        
        if (word.length() < 2) return; // Skip single letters unless specific (handled later if needed)

        dictionary.put(word, dictionary.getOrDefault(word, 0L) + weight);
    }

    private static void addPhrase(String phrase, long weight) {
        if (phrase == null) return;
        String[] words = phrase.split("\\s+|/|\\\\|\\(|\\)");
        for (String w : words) {
            addWord(w, weight);
        }
    }

    private static void extractFromExcel(String excelPath) {
        LOGGER.info("Scanning Excel definitions: " + excelPath);
        try {
            List<FieldDefinition> defs = ExcelFieldLoader.loadFieldDefinitions(excelPath);
            List<ExtractionRule> rules = ExcelFieldLoader.createRulesFromDefinitions(defs);
            for (ExtractionRule rule : rules) {
                // Menu names and keywords are critical technical terms
                addPhrase(rule.getMenuName(), 1000L);
                for (String kw : rule.getKeywords()) {
                    addPhrase(kw, 800L);
                }
                // Dropdown values are the exact words we want to correct TO
                if (rule.getListValues() != null) {
                    for (String val : rule.getListValues()) {
                        addPhrase(val, 2000L);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warning("Could not read Excel file: " + e.getMessage());
        }
    }

    private static void extractFromPdfs(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            LOGGER.info("No training PDFs folder found at " + folderPath + ". Skipping PDF extraction.");
            return;
        }

        File[] pdfs = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        if (pdfs == null || pdfs.length == 0) return;

        LOGGER.info("Found " + pdfs.length + " training PDFs. Extracting native text...");
        for (File pdf : pdfs) {
            try (PDDocument document = Loader.loadPDF(pdf)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                
                // Add words from PDF (lower weight than explicit Excel fields, but builds context)
                addPhrase(text, 10L);
                
            } catch (Exception e) {
                LOGGER.warning("Failed to extract text from " + pdf.getName() + ": " + e.getMessage());
            }
        }
    }

    private static void extractFromWeb(String url) {
        LOGGER.info("Scraping web glossary: " + url);
        try {
            Document doc = Jsoup.connect(url).get();
            String text = doc.text();
            addPhrase(text, 5L); // Web text is noisy, give it lowest weight
        } catch (Exception e) {
            LOGGER.warning("Could not scrape web: " + e.getMessage());
        }
    }

    private static void addBaseTerms() {
        // Base common words to prevent the spell checker from correcting "the" to "thk"
        String[] commonEnglish = {"the", "and", "for", "with", "this", "that", "from", "are", "will", "all"};
        for (String w : commonEnglish) addWord(w, 5000L);

        // Core PCB terms that might not be in the Excel file
        String[] corePcb = {
            "solder", "mask", "silk", "screen", "legend", "printing", "thickness", 
            "copper", "layer", "finish", "hasl", "enig", "osp", "immersion", 
            "tin", "silver", "gold", "plating", "pth", "npth", "via", "blind", 
            "buried", "impedance", "tolerance", "rohs", "compliant", "ul", 
            "flammability", "rating", "material", "fr4", "tg", "polyimide", 
            "cem", "halogen", "free", "panel", "array", "scoring", "routing",
            "v-cut", "countersink", "counterbore", "beveling", "edge", 
            "surface", "bottom", "top", "inner", "outer", "peelable", "carbon"
        };
        for (String w : corePcb) addWord(w, 1000L);
    }

    private static void writeDictionary(String outPath) {
        File outFile = new File(outPath);
        outFile.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outFile))) {
            for (Map.Entry<String, Long> entry : dictionary.entrySet()) {
                bw.write(entry.getKey() + " " + entry.getValue());
                bw.newLine();
            }
            LOGGER.info("Saved dictionary to " + outFile.getAbsolutePath());
        } catch (IOException e) {
            LOGGER.severe("Failed to save dictionary: " + e.getMessage());
        }
    }
}
