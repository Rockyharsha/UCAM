package mechecklist;

import javax.swing.*;
import java.util.logging.*;

/**
 * Entry point for the ME Checklist standalone application.
 *
 * Run via:
 * compile_and_run.bat (first time – builds the fat JAR)
 * run.bat (subsequent runs)
 *
 * When integrating into UCAM instead, just call:
 * new checklistMain(Ucamv6.ucam_job.name())
 * from any UCAM action listener – no Main.java needed there.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger("mechecklist");

    public static void main(String[] args) {
        setupLogging();

        LOGGER.info("=================================");
        LOGGER.info(" ME Checklist – Starting up...  ");
        LOGGER.info("=================================");

        // Use the system look-and-feel (matches Windows / the existing UCAM UI)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.warning("Could not set system L&F: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            try {
                // Empty string = standalone mode (no UCAM job pre-loaded)
                new checklistMain("");
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Fatal error launching ME Checklist", ex);
                JOptionPane.showMessageDialog(null,
                        "Failed to start ME Checklist:\n" + ex.getMessage(),
                        "Fatal Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    private static void setupLogging() {
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());

        Logger root = Logger.getLogger("mechecklist");
        root.setLevel(Level.ALL);
        root.setUseParentHandlers(false);
        // Remove existing handlers
        for (Handler h : root.getHandlers())
            root.removeHandler(h);
        root.addHandler(handler);
    }
}
