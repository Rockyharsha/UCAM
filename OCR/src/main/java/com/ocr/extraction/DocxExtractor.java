package com.ocr.extraction;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Extracts plain text from .docx files using Apache POI.
 */
public class DocxExtractor {
    private static final Logger LOGGER = Logger.getLogger(DocxExtractor.class.getName());

    /**
     * Extract all text content from a DOCX file.
     *
     * @param file the .docx file
     * @return extracted text, or empty string on failure
     * @throws IOException if the file cannot be read
     */
    public String extract(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

            String text = extractor.getText();
            LOGGER.info("Extracted text from DOCX: " + file.getName()
                    + " (" + (text != null ? text.length() : 0) + " chars)");
            return text != null ? text : "";
        }
    }
}
