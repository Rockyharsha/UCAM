package com.ocr.ui;

import com.ocr.Main;
import javax.swing.*;
import java.awt.*;
import java.util.logging.Logger;

/**
 * Main application window frame
 */
public class OCRApplicationFrame extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(OCRApplicationFrame.class.getName());
    
    public OCRApplicationFrame() {
        setTitle("Java OCR Document Analyzer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Create and add main panel
        OCRApplicationPanel mainPanel = new OCRApplicationPanel();
        add(mainPanel);
        
        LOGGER.info("OCR Application Frame initialized");
    }
    
    public static void main(String[] args) {
        Main.setupLogging();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                Logger.getLogger(OCRApplicationFrame.class.getName()).warning("Could not set system look and feel");
            }
            
            OCRApplicationFrame frame = new OCRApplicationFrame();
            frame.setVisible(true);
        });
    }
}
