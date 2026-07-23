package com.ocr.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete extraction result from a document.
 */
public class ExtractionResult {
    private String documentName;
    private String rawText;
    private LocalDateTime extractionTime;
    private String extractionMethod;    // "PDFBox", "Tesseract", "Mixed"
    private List<ExtractedField> fields;
    private Map<String, String> metadata;

    public ExtractionResult() {
        this.fields = new ArrayList<>();
        this.metadata = new HashMap<>();
        this.extractionTime = LocalDateTime.now();
    }

    public ExtractionResult(String documentName) {
        this();
        this.documentName = documentName;
    }

    // Getters and Setters
    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public LocalDateTime getExtractionTime() {
        return extractionTime;
    }

    public void setExtractionTime(LocalDateTime extractionTime) {
        this.extractionTime = extractionTime;
    }

    public String getExtractionMethod() {
        return extractionMethod;
    }

    public void setExtractionMethod(String extractionMethod) {
        this.extractionMethod = extractionMethod;
    }

    public List<ExtractedField> getFields() {
        return fields;
    }

    public void setFields(List<ExtractedField> fields) {
        this.fields = fields != null ? fields : new ArrayList<>();
    }

    public void addField(ExtractedField field) {
        if (this.fields == null) {
            this.fields = new ArrayList<>();
        }
        this.fields.add(field);
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void addMetadata(String key, String value) {
        this.metadata.put(key, value);
    }

    /**
     * Get field value by name
     */
    public String getFieldValue(String fieldName) {
        return fields.stream()
                .filter(f -> f.getFieldName().equals(fieldName))
                .findFirst()
                .map(ExtractedField::getValue)
                .orElse(null);
    }

    /**
     * Get average confidence across all fields
     */
    public double getAverageConfidence() {
        if (fields.isEmpty()) return 0.0;
        return fields.stream()
                .mapToDouble(ExtractedField::getConfidence)
                .average()
                .orElse(0.0);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "ExtractionResult{" +
                "documentName='" + documentName + '\'' +
                ", extractionTime=" + extractionTime.format(formatter) +
                ", extractionMethod='" + extractionMethod + '\'' +
                ", fieldsCount=" + fields.size() +
                ", averageConfidence=" + String.format("%.2f", getAverageConfidence()) +
                '}';
    }
}
