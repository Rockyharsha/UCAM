package com.ocr.mapping;

import com.ocr.models.FieldDefinition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Maps OCR-extracted field names (menu names) to SAP/iQuote field identifiers.
 *
 * <p>The mapping is built from the Excel field definitions file. This class
 * provides a static lookup from menu-name → SAP-field-name and basic
 * value normalization for SAP compatibility.</p>
 */
public class FieldMapper {
    private static final Logger LOGGER = Logger.getLogger(FieldMapper.class.getName());

    /** menuName (upper-cased) → sapFieldName */
    private static final Map<String, String> menuToSap = new HashMap<>();

    /** sapFieldName (upper-cased) → menuName */
    private static final Map<String, String> sapToMenu = new HashMap<>();

    /**
     * Initialize the mapper from a list of field definitions (typically from Excel).
     * Call this once during application startup.
     */
    public static void init(List<FieldDefinition> definitions) {
        menuToSap.clear();
        sapToMenu.clear();

        if (definitions == null) {
            return;
        }

        for (FieldDefinition def : definitions) {
            String menu = def.getMenuName().trim();
            String sap = def.getSapFieldName().trim();
            if (!menu.isEmpty() && !sap.isEmpty()) {
                menuToSap.put(menu.toUpperCase(), sap);
                sapToMenu.put(sap.toUpperCase(), menu);
            }
        }

        LOGGER.info("FieldMapper initialized with " + menuToSap.size() + " mappings");
    }

    /**
     * Map an OCR-extracted field name (menu name) to the corresponding SAP field.
     *
     * @param menuName the extracted field name (e.g., "PCB Finished Thickness (mm)")
     * @return the SAP field name (e.g., "U_Laminatethick"), or null if unmapped
     */
    public static String mapMenuToSap(String menuName) {
        if (menuName == null || menuName.isBlank()) {
            return null;
        }
        return menuToSap.get(menuName.trim().toUpperCase());
    }

    /**
     * Reverse-map a SAP field name back to the menu name.
     */
    public static String mapSapToMenu(String sapField) {
        if (sapField == null || sapField.isBlank()) {
            return null;
        }
        return sapToMenu.get(sapField.trim().toUpperCase());
    }

    /**
     * Normalize a value for SAP insertion.
     * Cleans whitespace, trims, and handles common OCR artifacts.
     */
    public static String normalizeValueForSap(String fieldName, String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return "";
        }

        String value = rawValue.trim()
                .replaceAll("\\s+", " ")       // collapse whitespace
                .replaceAll("[\\r\\n]+", " ");  // remove line breaks

        return value;
    }

    /**
     * Check if a mapping exists for the given menu name.
     */
    public static boolean hasMappingFor(String menuName) {
        if (menuName == null || menuName.isBlank()) {
            return false;
        }
        return menuToSap.containsKey(menuName.trim().toUpperCase());
    }
}
