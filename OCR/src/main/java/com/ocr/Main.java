package com.ocr;

import com.ocr.ui.OCRApplicationFrame;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.ConsoleHandler;
import java.util.logging.SimpleFormatter;

/**
 * Application entry point - Main.java
 * 
 * Java OCR Application - Extract and analyze text from PDF documents
 * using PDFBox and Tesseract OCR engine with rule-based field extraction.
 */
public class Main {
    private static final Logger LOGGER = Logger.getLogger("com.ocr");
    private static boolean loggingConfigured = false;
    
    public static void main(String[] args) {
        // Configure logging
        setupLogging();
        
        LOGGER.info("====================================");
        LOGGER.info("Java OCR Application Starting...");
        LOGGER.info("====================================");
        
        try {
            // Launch UI
            OCRApplicationFrame frame = new OCRApplicationFrame();
            frame.setVisible(true);
            
            LOGGER.info("Application started successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Fatal error: " + e.getMessage(), e);
            System.exit(1);
        }
    }
    
    /**
     * Configure application logging
     */
    public static synchronized void setupLogging() {
        if (loggingConfigured) {
            return;
        }

        try {
            ConsoleHandler handler = new ConsoleHandler();
            handler.setLevel(Level.ALL);
            
            SimpleFormatter formatter = new SimpleFormatter();
            handler.setFormatter(formatter);
            
            // Configure root logger for all com.ocr packages
            Logger rootLogger = Logger.getLogger("com.ocr");
            rootLogger.setLevel(Level.ALL);

            Logger julRoot = Logger.getLogger("");
            for (java.util.logging.Handler h : julRoot.getHandlers()) {
                julRoot.removeHandler(h);
            }
            for (java.util.logging.Handler h : rootLogger.getHandlers()) {
                rootLogger.removeHandler(h);
            }

            rootLogger.addHandler(handler);
            rootLogger.setUseParentHandlers(false);
            loggingConfigured = true;
            
        } catch (Exception e) {
            System.err.println("Error setting up logging: " + e.getMessage());
        }
    }
}
