package com.ocr.integration;

import com.ocr.mapping.FieldMapper;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.logging.Logger;

/**
 * OCR Integration with iQuote database support.
 * Creates the RFQ structure when needed and applies OCR-extracted data.
 */
public class OCRIntegrationWithDefaults {
    private static final Logger LOGGER = Logger.getLogger(OCRIntegrationWithDefaults.class.getName());
    private final Connection mysqlConn;

    public OCRIntegrationWithDefaults(Connection mysqlConn) {
        this.mysqlConn = mysqlConn;
    }

    public void createFullRFQ(String itemCode, String partNo, String engineer) throws SQLException {
        Statement stmt = mysqlConn.createStatement();

        String logSql = "INSERT INTO `rfq`.`rfq_log` (itemcode, partno, engineer, cam_partno) "
                + "VALUES (?, ?, ?, '-') "
                + "ON DUPLICATE KEY UPDATE itemcode = itemcode";

        try (PreparedStatement ps = mysqlConn.prepareStatement(logSql)) {
            ps.setString(1, itemCode);
            ps.setString(2, partNo);
            ps.setString(3, engineer);
            ps.executeUpdate();
            LOGGER.info("RFQ Log entry created for: " + itemCode);
        }

        String createTable = "CREATE TABLE IF NOT EXISTS `rfq_data`.`" + itemCode + "` ("
                + "idvar VARCHAR(100) PRIMARY KEY, "
                + "value LONGTEXT NOT NULL)";
        stmt.executeUpdate(createTable);
        LOGGER.info("RFQ Data table created: " + itemCode);

        String query = "SELECT * FROM `rfq`.`rfq_params_beta`";
        ResultSet rs = stmt.executeQuery(query);

        while (rs.next()) {
            String idVar = rs.getString("idrfqvar");
            String widget = rs.getString("widget");

            String value;
            if ("b".equals(widget)) {
                value = "RUN";
            } else if ("U_ItemCode".equals(idVar)) {
                value = itemCode;
            } else {
                value = "-";
            }

            String insert = "INSERT INTO `rfq_data`.`" + itemCode + "` (idvar, value) "
                    + "VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE value = VALUES(value)";

            try (PreparedStatement ps = mysqlConn.prepareStatement(insert)) {
                ps.setString(1, idVar);
                ps.setString(2, value);
                ps.executeUpdate();
            }
        }

        rs.close();
        stmt.close();
        LOGGER.info("RFQ structure initialized with defaults");
    }

    public void applyOCRData(String itemCode, Map<String, String> ocrData) throws SQLException {
        for (Map.Entry<String, String> entry : ocrData.entrySet()) {
            String ocrField = entry.getKey();
            String value = FieldMapper.normalizeValueForSap(ocrField, entry.getValue());

            if (value.isEmpty()) {
                LOGGER.info("Skipping OCR update for " + ocrField + " (no value)");
                continue;
            }

            String sapField = FieldMapper.mapMenuToSap(ocrField);
            if (sapField == null || sapField.trim().isEmpty()) {
                LOGGER.warning("Skipping unmapped OCR field: " + ocrField);
                continue;
            }

            String sql = "UPDATE `rfq_data`.`" + itemCode + "` SET value = ? WHERE idvar = ?";

            try (PreparedStatement ps = mysqlConn.prepareStatement(sql)) {
                ps.setString(1, value);
                ps.setString(2, sapField);
                int rowsUpdated = ps.executeUpdate();
                if (rowsUpdated > 0) {
                    LOGGER.info("Applied OCR data: " + sapField + " = " + value);
                } else {
                    LOGGER.warning("No rfq_data row found for mapped field: " + sapField);
                }
            }

            updateDefaultValue(sapField, value);
        }
    }

    private void updateDefaultValue(String fieldName, String value) throws SQLException {
        DatabaseMetaData meta = mysqlConn.getMetaData();
        ResultSet rs = meta.getTables(null, "rfq_defvalue", fieldName.toLowerCase(), null);

        if (rs.next()) {
            String checkSql = "SELECT COUNT(*) FROM `rfq_defvalue`.`" + fieldName.toLowerCase() + "` WHERE varvalue = ?";

            try (PreparedStatement checkStmt = mysqlConn.prepareStatement(checkSql)) {
                checkStmt.setString(1, value);
                ResultSet rsCheck = checkStmt.executeQuery();
                rsCheck.next();

                if (rsCheck.getInt(1) == 0) {
                    String insertSql = "INSERT INTO `rfq_defvalue`.`" + fieldName.toLowerCase() + "` (idvar, varvalue) VALUES('0', ?)";

                    try (PreparedStatement insertStmt = mysqlConn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, value);
                        insertStmt.executeUpdate();
                        LOGGER.info("Updated default value for: " + fieldName);
                    }
                }
            }
        }

        rs.close();
    }

    public void processOCR(String itemCode, String partNo, String engineer,
                           Map<String, String> ocrData) throws SQLException {
        LOGGER.info("Starting OCR processing for itemCode: " + itemCode);

        DatabaseMetaData meta = mysqlConn.getMetaData();
        boolean tableExists;
        try (ResultSet rs = meta.getTables(null, "rfq_data", itemCode, null)) {
            tableExists = rs.next();
        }

        if (!tableExists) {
            createFullRFQ(itemCode, partNo, engineer);
        } else {
            LOGGER.info("RFQ table already exists for: " + itemCode + ", skipping creation");
        }

        applyOCRData(itemCode, ocrData);
        LOGGER.info("OCR Processing Completed for: " + itemCode);
    }
}
