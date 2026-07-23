package com.ocr.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a field extraction rule derived from the Excel field definitions.
 *
 * <p>Each rule describes one SAP field to extract:</p>
 * <ul>
 *   <li><b>menuName</b> — the human-readable field name ("PCB Finished Thickness (mm)").</li>
 *   <li><b>sapFieldName</b> — the SAP/iQuote column name ("U_Laminatethick").</li>
 *   <li><b>sqlFieldType</b> — the field type ("DDL", "AN", "Numeric …").</li>
 *   <li><b>listValues</b> — allowed drop-down values (empty for free-text fields).</li>
 *   <li><b>keywords</b> — anchor keywords/synonyms used to locate the value in text.</li>
 * </ul>
 */
public class ExtractionRule {
    private final String menuName;
    private final String sapFieldName;
    private final String sqlFieldType;
    private final List<String> listValues;
    private final List<String> keywords;

    public ExtractionRule(String menuName, String sapFieldName, String sqlFieldType,
                          List<String> listValues, List<String> keywords) {
        this.menuName = menuName != null ? menuName.trim() : "";
        this.sapFieldName = sapFieldName != null ? sapFieldName.trim() : "";
        this.sqlFieldType = sqlFieldType != null ? sqlFieldType.trim() : "";
        this.listValues = listValues != null ? new ArrayList<>(listValues) : new ArrayList<>();
        this.keywords = keywords != null ? new ArrayList<>(keywords) : new ArrayList<>();
    }

    public String getMenuName() {
        return menuName;
    }

    public String getSapFieldName() {
        return sapFieldName;
    }

    public String getSqlFieldType() {
        return sqlFieldType;
    }

    public List<String> getListValues() {
        return Collections.unmodifiableList(listValues);
    }

    public List<String> getKeywords() {
        return Collections.unmodifiableList(keywords);
    }

    public boolean hasListValues() {
        return !listValues.isEmpty();
    }

    @Override
    public String toString() {
        return "ExtractionRule{" +
                "menuName='" + menuName + '\'' +
                ", sapField='" + sapFieldName + '\'' +
                ", type='" + sqlFieldType + '\'' +
                ", keywords=" + keywords.size() +
                ", listValues=" + listValues.size() +
                '}';
    }
}
