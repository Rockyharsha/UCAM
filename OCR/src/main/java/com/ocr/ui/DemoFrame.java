package com.ocr.ui;

import com.ocr.Main;

import javax.swing.*;
import java.util.logging.Logger;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  DEMO MODE LAUNCHER  --  LOCAL TESTING ONLY, DO NOT SEND TO LEAD
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Standalone window that hosts the DemoPanel so you can run and test the
 * OCR pipeline locally without connecting to any database.
 *
 * How to launch from the IDE:
 *   Run the main() method of this class directly (not Main or OCRApplicationFrame).
 *
 * How to launch from command line after building:
 *   java -cp target\ocr-1.0-SNAPSHOT-jar-with-dependencies.jar com.ocr.ui.DemoFrame
 *
 * NOTE: This file is intentionally separate from the production codebase.
 *       Keep it local; do NOT include it in the files sent to your lead.
 */
public class DemoFrame extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(DemoFrame.class.getName());

    public DemoFrame() {
        setTitle("OCR Demo Mode  --  Local Testing (No DB)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setResizable(true);

        add(new DemoPanel());

        LOGGER.info("Demo Frame initialised");
    }

    /**
     * Entry point for the Demo Mode window.
     * Run this class instead of Main / OCRApplicationFrame when you want to
     * test OCR results without a database connection.
     */
    public static void main(String[] args) {
        // Initialise logging the same way as the main app
        Main.setupLogging();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                Logger.getLogger(DemoFrame.class.getName())
                      .warning("Could not set system look and feel: " + e.getMessage());
            }

            DemoFrame frame = new DemoFrame();
            frame.setVisible(true);
            LOGGER.info("Demo Mode started");
        });
    }
}
