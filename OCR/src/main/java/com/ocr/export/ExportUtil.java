package com.ocr.export;

import com.ocr.models.ExtractionResult;
import com.ocr.models.ExtractedField;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Export results to CSV and JSON formats
 */
public class ExportUtil {
    private static final Logger LOGGER = Logger.getLogger(ExportUtil.class.getName());
    
    /**
     * Export extraction result to CSV file
     */
    public static void exportToCSV(ExtractionResult result, String outputPath) throws IOException {
        LOGGER.info("Exporting to CSV: " + outputPath);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            // Write header
            writer.println("Document,Field Name,Value,Confidence,Rule ID");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            // Write data rows
            for (ExtractedField field : result.getFields()) {
                writer.printf("\"%s\",\"%s\",\"%s\",%.2f,\"%s\"%n",
                    escapeCSV(result.getDocumentName()),
                    escapeCSV(field.getFieldName()),
                    escapeCSV(field.getValue()),
                    field.getConfidence(),
                    escapeCSV(field.getRuleId() != null ? field.getRuleId() : "")
                );
            }
            
            LOGGER.info("CSV export completed: " + outputPath);
        }
    }

    /**
     * Export a list of extraction results to one combined CSV file
     */
    public static void exportBatchToCSV(List<ExtractionResult> results, String outputPath) throws IOException {
        LOGGER.info("Exporting batch to CSV: " + outputPath);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            writer.println("Document,Field Name,Value,Confidence,Rule ID");
            for (ExtractionResult result : results) {
                for (ExtractedField field : result.getFields()) {
                    writer.printf("\"%s\",\"%s\",\"%s\",%.2f,\"%s\"%n",
                        escapeCSV(result.getDocumentName()),
                        escapeCSV(field.getFieldName()),
                        escapeCSV(field.getValue()),
                        field.getConfidence(),
                        escapeCSV(field.getRuleId() != null ? field.getRuleId() : "")
                    );
                }
            }
            LOGGER.info("Batch CSV export completed: " + outputPath);
        }
    }

    /**
     * Export a list of extraction results to one combined JSON file
     */
    public static void exportBatchToJSON(List<ExtractionResult> results, String outputPath) throws IOException {
        LOGGER.info("Exporting batch to JSON: " + outputPath);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            StringBuilder json = new StringBuilder();
            json.append("[\n");

            for (int i = 0; i < results.size(); i++) {
                ExtractionResult result = results.get(i);
                json.append("  {\n");
                json.append("    \"document\": \"").append(escapeJSON(result.getDocumentName())).append("\",\n");
                json.append("    \"extractionTime\": \"").append(result.getExtractionTime()).append("\",\n");
                json.append("    \"extractionMethod\": \"").append(result.getExtractionMethod()).append("\",\n");
                json.append("    \"averageConfidence\": ").append(String.format("%.2f", result.getAverageConfidence())).append(",\n");
                json.append("    \"fields\": [\n");

                List<ExtractedField> fields = result.getFields();
                for (int j = 0; j < fields.size(); j++) {
                    ExtractedField field = fields.get(j);
                    json.append("      {\n");
                    json.append("        \"fieldName\": \"").append(escapeJSON(field.getFieldName())).append("\",\n");
                    json.append("        \"value\": \"").append(escapeJSON(field.getValue())).append("\",\n");
                    json.append("        \"confidence\": ").append(String.format("%.2f", field.getConfidence())).append(",\n");
                    json.append("        \"ruleId\": \"").append(escapeJSON(field.getRuleId() != null ? field.getRuleId() : "")).append("\"\n");
                    json.append("      }");
                    if (j < fields.size() - 1) {
                        json.append(",");
                    }
                    json.append("\n");
                }

                json.append("    ]\n");
                json.append("  }");
                if (i < results.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }

            json.append("]\n");
            writer.print(json.toString());
            LOGGER.info("Batch JSON export completed: " + outputPath);
        }
    }

    /**
     * Export extraction result to JSON file
     */
    public static void exportToJSON(ExtractionResult result, String outputPath) throws IOException {
        LOGGER.info("Exporting to JSON: " + outputPath);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"document\": \"").append(escapeJSON(result.getDocumentName())).append("\",\n");
            json.append("  \"extractionTime\": \"").append(result.getExtractionTime()).append("\",\n");
            json.append("  \"extractionMethod\": \"").append(result.getExtractionMethod()).append("\",\n");
            json.append("  \"averageConfidence\": ").append(String.format("%.2f", result.getAverageConfidence())).append(",\n");
            json.append("  \"fields\": [\n");
            
            List<ExtractedField> fields = result.getFields();
            for (int i = 0; i < fields.size(); i++) {
                ExtractedField field = fields.get(i);
                json.append("    {\n");
                json.append("      \"fieldName\": \"").append(escapeJSON(field.getFieldName())).append("\",\n");
                json.append("      \"value\": \"").append(escapeJSON(field.getValue())).append("\",\n");
                json.append("      \"confidence\": ").append(String.format("%.2f", field.getConfidence())).append(",\n");
                json.append("      \"ruleId\": \"").append(escapeJSON(field.getRuleId() != null ? field.getRuleId() : "")).append("\"\n");
                json.append("    }");
                if (i < fields.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }
            
            json.append("  ]\n");
            json.append("}\n");
            
            writer.print(json.toString());
            LOGGER.info("JSON export completed: " + outputPath);
        }
    }
    
    /**
     * Escape special characters for CSV
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains("\"") || value.contains(",") || value.contains("\n")) {
            return value.replace("\"", "\"\"");
        }
        return value;
    }
    
    /**
     * Escape special characters for JSON
     */
    private static String escapeJSON(String value) {
        if (value == null) return "";
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
