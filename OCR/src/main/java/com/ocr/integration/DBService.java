package com.ocr.integration;

import com.ocr.config.AppConfig;
import com.ocr.models.ExtractionResult;
import com.ocr.models.ExtractionRule;
import com.ocr.models.ExtractedField;
import org.json.JSONArray;
import org.json.JSONObject;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.logging.Logger;

/**
 * Handles persistence into UCAM database and iQuote trigger support.
 */
public class DBService {
    private static final Logger LOGGER = Logger.getLogger(DBService.class.getName());

    public static Connection getConnection() throws SQLException {
        String url = AppConfig.getDbUrl();
        String user = AppConfig.getDbUser();
        String password = AppConfig.getDbPassword();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Save extraction records into ucam_extraction_results table.
     * The table stores one row per itemcode to match downstream search expectations.
     */
    public static void saveExtractionResult(ExtractionResult result) throws SQLException {
        saveExtractionResult(result, null);
    }

    public static void saveExtractionResult(ExtractionResult result, String explicitItemCode) throws SQLException {
        if (result == null || result.getFields().isEmpty()) {
            LOGGER.warning("No extraction data to save.");
            return;
        }

        String createSql = "CREATE TABLE IF NOT EXISTS ucam_extraction_results ("
                + "itemcode VARCHAR(255) PRIMARY KEY,"
                + "document_name VARCHAR(512),"
                + "extraction_time DATETIME,"
                + "extraction_method VARCHAR(100),"
                + "field_count INT DEFAULT 0,"
                + "fields_json LONGTEXT,"
                + "status VARCHAR(50) DEFAULT 'PENDING'"
                + ")";

        String insertSql = "INSERT INTO ucam_extraction_results "
                + "(itemcode, document_name, extraction_time, extraction_method, field_count, fields_json, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE document_name = VALUES(document_name), extraction_time = VALUES(extraction_time), "
                + "extraction_method = VALUES(extraction_method), field_count = VALUES(field_count), "
                + "fields_json = VALUES(fields_json), status = VALUES(status)";

        try (Connection conn = getConnection();
             Statement schemaStmt = conn.createStatement();
             PreparedStatement createStmt = conn.prepareStatement(createSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            createStmt.execute();
            ensureExtractionResultsSchema(conn, schemaStmt);

            String documentName = result.getDocumentName();

            // --- BUG FIX: prefer OCR-extracted "Item Code" field over filename prefix ---
            String itemCode;
            if (explicitItemCode != null && !explicitItemCode.trim().isEmpty()) {
                itemCode = explicitItemCode.trim();
            } else {
                // Search extracted fields first
                String ocrItemCode = null;
                for (com.ocr.models.ExtractedField field : result.getFields()) {
                    String fn = field.getFieldName();
                    if (fn != null && fn.trim().equalsIgnoreCase("Item Code")) {
                        String val = field.getValue();
                        if (val != null && !val.trim().isEmpty() && !val.trim().equals("(not found)")) {
                            ocrItemCode = val.trim();
                            break;
                        }
                    }
                }
                itemCode = (ocrItemCode != null) ? ocrItemCode : resolveItemCode(null, documentName);
            }
            // -------------------------------------------------------------------------

            String fieldsJson = toFieldsJson(result.getFields()).toString();

            insertStmt.setString(1, itemCode);
            insertStmt.setString(2, documentName);
            insertStmt.setTimestamp(3, java.sql.Timestamp.valueOf(result.getExtractionTime()));
            insertStmt.setString(4, result.getExtractionMethod());
            insertStmt.setInt(5, result.getFields().size());
            insertStmt.setString(6, fieldsJson);
            insertStmt.setString(7, "PENDING");
            insertStmt.executeUpdate();

            LOGGER.info("Saved extraction results to UCAM DB with itemcode: " + itemCode);
        }
    }

    /**
     * Simulate triggering iQuote (or update SAP) by marking records as READY.
     * Implementation is a placeholder for actual integration.
     */
    public static void triggerIquoteForPendingRecords() throws SQLException {
        String updateSql = "UPDATE ucam_extraction_results SET status = 'READY_FOR_SAP' WHERE status = 'PENDING'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            int count = stmt.executeUpdate();
            LOGGER.info("Triggered iQuote for " + count + " records.");
        }
    }

    /**
     * Persist field definitions to DB for analysis and rule tracking.
     */
    public static void saveFieldDefinitions(List<ExtractionRule> rules) throws SQLException {
        if (rules == null || rules.isEmpty()) {
            LOGGER.warning("No field definitions to save.");
            return;
        }

        String createSql = "CREATE TABLE IF NOT EXISTS ucam_idoc_fields ("
                + "id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "field_name VARCHAR(255),"
                + "sap_field VARCHAR(255),"
                + "field_type VARCHAR(50),"
                + "keywords TEXT,"
                + "list_values TEXT"
                + ")";

        String insertSql = "INSERT INTO ucam_idoc_fields (field_name, sap_field, field_type, keywords, list_values) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement createStmt = conn.prepareStatement(createSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            createStmt.execute();
            for (ExtractionRule rule : rules) {
                insertStmt.setString(1, rule.getMenuName());
                insertStmt.setString(2, rule.getSapFieldName());
                insertStmt.setString(3, rule.getSqlFieldType());
                insertStmt.setString(4, String.join(", ", rule.getKeywords()));
                insertStmt.setString(5, String.join(", ", rule.getListValues()));
                insertStmt.executeUpdate();
            }

            LOGGER.info("Saved " + rules.size() + " field definitions to DB.");
        }
    }

    private static String resolveItemCode(String explicitItemCode, String documentName) {
        if (explicitItemCode != null && !explicitItemCode.trim().isEmpty()) {
            return explicitItemCode.trim();
        }

        if (documentName == null || documentName.trim().isEmpty()) {
            return "UNKNOWN_ITEM";
        }

        String cleaned = documentName.trim();
        int extensionIndex = cleaned.lastIndexOf('.');
        if (extensionIndex > 0) {
            cleaned = cleaned.substring(0, extensionIndex);
        }

        String[] separators = {"_", " ", "-"};
        for (String separator : separators) {
            int separatorIndex = cleaned.indexOf(separator);
            if (separatorIndex > 0) {
                return cleaned.substring(0, separatorIndex).trim();
            }
        }

        return cleaned;
    }

    private static JSONArray toFieldsJson(List<ExtractedField> fields) {
        JSONArray array = new JSONArray();
        for (ExtractedField field : fields) {
            JSONObject obj = new JSONObject();
            obj.put("fieldName", field.getFieldName() != null ? field.getFieldName() : "");
            obj.put("value", field.getValue() != null ? field.getValue() : "");
            obj.put("confidence", field.getConfidence());
            obj.put("ruleId", field.getRuleId() != null ? field.getRuleId() : "");
            array.put(obj);
        }
        return array;
    }

    private static void ensureExtractionResultsSchema(Connection conn, Statement stmt) {
        ensureColumnExists(conn, stmt, "ucam_extraction_results", "field_count", "INT DEFAULT 0");
        ensureColumnExists(conn, stmt, "ucam_extraction_results", "fields_json", "LONGTEXT");
        ensureColumnExists(conn, stmt, "ucam_extraction_results", "status", "VARCHAR(50) DEFAULT 'PENDING'");
    }

    private static void ensureColumnExists(Connection conn, Statement stmt, String tableName, String columnName, String sqlType) {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet columns = metaData.getColumns(conn.getCatalog(), null, tableName, columnName)) {
                if (!columns.next()) {
                    stmt.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + sqlType);
                }
            }
        } catch (SQLException ex) {
            LOGGER.fine("Schema update skipped for " + tableName + "." + columnName + ": " + ex.getMessage());
        }
    }
}
