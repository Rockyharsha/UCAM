package com.ocr.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FieldDefinition {
    private final String menuName;
    private final String sapFieldName;
    private final String sqlFieldType;
    private final List<String> listValues;
    private final String databaseTable;

    public FieldDefinition(String menuName, String sapFieldName, String sqlFieldType,
                           List<String> listValues, String databaseTable) {
        this.menuName = menuName != null ? menuName.trim() : "";
        this.sapFieldName = sapFieldName != null ? sapFieldName.trim() : "";
        this.sqlFieldType = sqlFieldType != null ? sqlFieldType.trim() : "";
        this.listValues = listValues != null ? new ArrayList<>(listValues) : new ArrayList<>();
        this.databaseTable = databaseTable != null ? databaseTable.trim() : "";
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

    public String getDatabaseTable() {
        return databaseTable;
    }

    public boolean hasListValues() {
        return !listValues.isEmpty();
    }
}
