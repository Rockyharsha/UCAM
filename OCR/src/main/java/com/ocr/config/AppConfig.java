package com.ocr.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Centralized application configuration.
 * Loads settings from resources/config.properties and provides typed accessors.
 */
public class AppConfig {
    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    private static final String CONFIG_FILE = "resources/config.properties";

    private static final Properties props = new Properties();
    private static boolean loaded = false;

    static {
        reload();
    }

    // ── Public accessors ────────────────────────────────────────────────

    /** Tesseract tessdata directory. */
    public static String getTesseractDataPath() {
        return get("tesseract.datapath", "C:\\Program Files\\Tesseract-OCR\\tessdata");
    }

    /** OCR language code (e.g. "eng"). */
    public static String getOcrLanguage() {
        return get("tesseract.language", "eng");
    }

    /** Maximum pages to OCR per document. */
    public static int getMaxPages() {
        try {
            return Integer.parseInt(get("max.pages", "10"));
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    /** Base DPI for rendering PDF pages to images. Higher = better accuracy, more memory. */
    public static int getOcrDpiBase() {
        try {
            return Integer.parseInt(get("ocr.dpi.base", "500"));
        } catch (NumberFormatException e) {
            return 500;
        }
    }

    /** Maximum image size in megapixels (memory guard). */
    public static int getOcrMaxMegapixels() {
        try {
            return Integer.parseInt(get("ocr.max.megapixels", "80"));
        } catch (NumberFormatException e) {
            return 80;
        }
    }

    /** Whether zone-based extraction is enabled for technical drawings. */
    public static boolean isZoneExtractionEnabled() {
        return Boolean.parseBoolean(get("ocr.zones.enabled", "true"));
    }

    /** Whether to disable Tesseract's English dictionary for PCB documents. */
    public static boolean isDictionaryDisabled() {
        return Boolean.parseBoolean(get("ocr.disable.dictionary", "true"));
    }

    /** Whether CSV export is enabled. */
    public static boolean isCsvExportEnabled() {
        return Boolean.parseBoolean(get("output.format.csv", "true"));
    }

    /** Whether JSON export is enabled. */
    public static boolean isJsonExportEnabled() {
        return Boolean.parseBoolean(get("output.format.json", "true"));
    }

    /** Path to the field-mapping JSON file (fallback if Excel is absent). */
    public static String getFieldMappingFile() {
        return get("field.mapping.file", "resources/field_mapping.json");
    }

    /** JDBC URL for the UCAM / iQuote database. */
    public static String getDbUrl() {
        return get("db.url", "jdbc:mysql://localhost:3306/ucam");
    }

    /** Database username. */
    public static String getDbUser() {
        return get("db.user", "root");
    }

    /** Database password. */
    public static String getDbPassword() {
        return get("db.password", "");
    }

    // ── Generic property access ─────────────────────────────────────────

    public static String get(String key) {
        ensureLoaded();
        return props.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        ensureLoaded();
        return props.getProperty(key, defaultValue);
    }

    // ── Loading ─────────────────────────────────────────────────────────

    /** Re-read config.properties from disk. */
    public static synchronized void reload() {
        props.clear();
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
                LOGGER.info("Configuration loaded from: " + CONFIG_FILE);
            } catch (IOException e) {
                LOGGER.severe("Error loading config: " + e.getMessage());
                applyDefaults();
            }
        } else {
            LOGGER.warning("Config file not found (" + CONFIG_FILE + "), using defaults");
            applyDefaults();
        }
        loaded = true;
    }

    private static void applyDefaults() {
        props.setProperty("tesseract.datapath", "C:\\Program Files\\Tesseract-OCR\\tessdata");
        props.setProperty("tesseract.language", "eng");
        props.setProperty("max.pages", "10");
        props.setProperty("output.format.csv", "true");
        props.setProperty("output.format.json", "true");
    }

    private static void ensureLoaded() {
        if (!loaded) {
            reload();
        }
    }
}
