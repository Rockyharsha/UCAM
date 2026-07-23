package com.ocr.models;

/**
 * Represents a single extracted field from a document.
 */
public class ExtractedField {
    private String fieldName;
    private String value;
    private double confidence;        // 0.0 to 1.0
    private String ruleId;            // Which rule matched
    private boolean isHighlighted;
    private int startIndex;           // Position in text where value starts (-1 if not found)
    private int endIndex;             // Position in text where value ends (-1 if not found)
    private String tolerance;         // Optional: tolerance string e.g. "±10%" or "±0.16 mm"

    public ExtractedField() {
        this.confidence = 1.0;
        this.startIndex = -1;
        this.endIndex = -1;
    }

    public ExtractedField(String fieldName, String value) {
        this.fieldName = fieldName;
        this.value = value;
        this.confidence = 1.0;
        this.startIndex = -1;
        this.endIndex = -1;
    }

    public ExtractedField(String fieldName, String value, double confidence) {
        this.fieldName = fieldName;
        this.value = value;
        this.confidence = Math.min(1.0, Math.max(0.0, confidence));
        this.startIndex = -1;
        this.endIndex = -1;
    }

    // Getters and Setters
    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = Math.min(1.0, Math.max(0.0, confidence));
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public boolean isHighlighted() {
        return isHighlighted;
    }

    public void setHighlighted(boolean highlighted) {
        isHighlighted = highlighted;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }

    public String getTolerance() {
        return tolerance;
    }

    public void setTolerance(String tolerance) {
        this.tolerance = tolerance;
    }

    /** Returns true if a tolerance value was captured alongside the nominal. */
    public boolean hasTolerance() {
        return tolerance != null && !tolerance.isBlank();
    }

    @Override
    public String toString() {
        return "ExtractedField{" +
                "fieldName='" + fieldName + '\'' +
                ", value='" + value + '\'' +
                (tolerance != null ? ", tolerance='" + tolerance + '\'': "") +
                ", confidence=" + String.format("%.2f", confidence) +
                '}';
    }
}
