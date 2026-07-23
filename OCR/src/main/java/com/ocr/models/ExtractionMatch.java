package com.ocr.models;

/**
 * Represents a matched string value along with its exact character position in the raw text.
 */
public class ExtractionMatch {
    private final String value;
    private final int startIndex;
    private final int endIndex;

    public ExtractionMatch(String value, int startIndex, int endIndex) {
        this.value = value;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    public String getValue() {
        return value;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public boolean isEmpty() {
        return value == null || value.isEmpty();
    }
}
