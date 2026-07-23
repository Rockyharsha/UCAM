# Java OCR Application - API Documentation

Complete API reference for all classes and methods.

## Table of Contents
- [Models](#models)
- [Services](#services)
- [UI](#ui)
- [Utilities](#utilities)

---

## Models

### Rule
Represents an extraction rule with keywords and mapped values.

**Package:** `com.ocr.models`

#### Constructor
```java
Rule(String id, String fieldName, String keyword1, String keyword2, String mappedValue)
```
- `id`: Unique rule identifier
- `fieldName`: Output field name
- `keyword1`: Primary search term (required)
- `keyword2`: Secondary search term or "-" for single keyword
- `mappedValue`: Value to assign when rule matches

#### Key Methods

**matches(String text): boolean**
```java
// Returns true if rule's keywords are found in text
boolean isMatch = rule.matches(documentText);
```

Logic:
- Single keyword (keyword2 == "-"): Checks if keyword1 exists
- Dual keyword: Checks if both keyword1 AND keyword2 exist

#### Properties
```java
String getId()                    // Get rule ID
void setId(String id)             // Set rule ID
String getFieldName()             // Get field name
void setFieldName(String name)    // Set field name
String getKeyword1()              // Get primary keyword
void setKeyword1(String k1)       // Set primary keyword
String getKeyword2()              // Get secondary keyword
void setKeyword2(String k2)       // Set secondary keyword
String getMappedValue()           // Get mapped value
void setMappedValue(String val)   // Set mapped value
boolean isActive()                // Check if active
void setActive(boolean active)    // Enable/disable rule
```

#### Example
```java
// Create a single keyword rule
Rule rule1 = new Rule("R001", "RoHS", "RoHS", "-", "Yes");

// Create a dual keyword rule
Rule rule2 = new Rule("R002", "Temperature", "Operating", "Temperature", "Check Document");

// Check if rule matches text
if (rule1.matches(documentText)) {
    System.out.println("Rule matched!");
}
```

---

### ExtractedField
Represents a single extracted field from a document.

**Package:** `com.ocr.models`

#### Constructor
```java
ExtractedField()                                    // Empty constructor
ExtractedField(String fieldName, String value)     // With name and value
ExtractedField(String fieldName, String value, 
               double confidence)                   // With confidence
```

#### Key Methods

**getFieldName(): String**
```java
String name = field.getFieldName();
```

**getValue(): String**
```java
String value = field.getValue();
```

**getConfidence(): double**
```java
double conf = field.getConfidence();  // 0.0 to 1.0
```

**setHighlighted(boolean): void**
```java
field.setHighlighted(true);  // Mark for highlighting in UI
```

#### Properties
```java
String fieldName           // Field name
String value               // Extracted value
double confidence          // 0.0 to 1.0
String ruleId              // Which rule matched
boolean isHighlighted      // For UI highlighting
```

#### Example
```java
ExtractedField field = new ExtractedField("RoHS Compliant", "Yes");
field.setConfidence(0.95);
field.setRuleId("R001");

System.out.println(field.getFieldName() + ": " + field.getValue());
// Output: RoHS Compliant: Yes
```

---

### ExtractionResult
Complete extraction result from a document.

**Package:** `com.ocr.models`

#### Constructor
```java
ExtractionResult()                      // Empty
ExtractionResult(String documentName)   // With document name
```

#### Key Methods

**addField(ExtractedField field): void**
```java
result.addField(field1);
result.addField(field2);
```

**getFields(): List<ExtractedField>**
```java
List<ExtractedField> allFields = result.getFields();
```

**getFieldValue(String fieldName): String**
```java
String value = result.getFieldValue("RoHS Compliant");
```

**getAverageConfidence(): double**
```java
double avg = result.getAverageConfidence();  // Average confidence across all fields
```

**addMetadata(String key, String value): void**
```java
result.addMetadata("page_count", "5");
```

#### Properties
```java
String documentName           // Source PDF filename
String rawText                // Complete extracted text
LocalDateTime extractionTime  // When extraction occurred
String extractionMethod       // "PDFBox", "Tesseract", "RuleEngine"
List<ExtractedField> fields   // All extracted fields
Map<String, String> metadata  // Additional metadata
```

#### Example
```java
ExtractionResult result = new ExtractionResult("document.pdf");
result.setRawText(extractedText);
result.setExtractionMethod("Tesseract");

ExtractedField field = new ExtractedField("Material", "Copper");
result.addField(field);

System.out.println(result.toString());
// ExtractionResult{documentName='document.pdf', ...}
```

---

## Services

### OCRService
Handles PDF text extraction using PDFBox and Tesseract.

**Package:** `com.ocr.services`

#### Constructor
```java
OCRService(String tesseractDataPath)                    // Default language (eng)
OCRService(String tesseractDataPath, String language)  // Custom language
```

#### Key Methods

**extractTextFromPDF(String filePath): String**
```java
// Main entry point for text extraction
String text = ocrService.extractTextFromPDF("document.pdf");
```

Strategy:
1. Tries PDFBox first (fast, for text PDFs)
2. Falls back to Tesseract OCR (slower, for scanned PDFs)

Throws:
- `IOException`: File not found or cannot be read
- `TesseractException`: OCR processing failed

**setTesseractDataPath(String dataPath): void**
```java
ocrService.setTesseractDataPath("C:\\Program Files\\Tesseract-OCR\\tessdata");
```

**setLanguage(String language): void**
```java
ocrService.setLanguage("fra");  // French
ocrService.setLanguage("deu");  // German
ocrService.setLanguage("eng");  // English (default)
```

**isTesseractConfigured(): boolean**
```java
if (ocrService.isTesseractConfigured()) {
    // Can use OCR
}
```

**isValidPDF(String filePath): boolean** (static)
```java
if (OCRService.isValidPDF("file.pdf")) {
    // Valid PDF file
}
```

#### Example
```java
OCRService ocr = new OCRService("C:\\Program Files\\Tesseract-OCR\\tessdata");
ocr.setLanguage("eng");

try {
    String text = ocr.extractTextFromPDF("invoice.pdf");
    System.out.println("Extracted: " + text.length() + " characters");
} catch (Exception e) {
    System.err.println("Error: " + e.getMessage());
}
```

---

### RuleEngine
Processes text against rules to extract specific fields.

**Package:** `com.ocr.services`

#### Constructor
```java
RuleEngine()  // Creates empty engine
```

#### Key Methods

**addRule(Rule rule): void**
```java
Rule rule = new Rule("R001", "Material", "Copper", "-", "Copper");
ruleEngine.addRule(rule);
```

**addRules(List<Rule> ruleList): void**
```java
List<Rule> rules = RulesLoader.getSampleRules();
ruleEngine.addRules(rules);
```

**processText(String text, String documentName): ExtractionResult**
```java
ExtractionResult result = ruleEngine.processText(
    extractedText,
    "document.pdf"
);
```

Returns ExtractionResult with:
- All matched fields
- Confidence scores
- Rule IDs
- Metadata

**getRulesByField(String fieldName): List<Rule>**
```java
List<Rule> fieldRules = ruleEngine.getRulesByField("RoHS Compliant");
```

**getAllRules(): List<Rule>**
```java
List<Rule> allRules = ruleEngine.getAllRules();
```

**getFieldNames(): List<String>**
```java
List<String> fields = ruleEngine.getFieldNames();
// ["RoHS Compliant", "Material", "Temperature Range", ...]
```

**getRuleCount(): int**
```java
int count = ruleEngine.getRuleCount();
```

**clearRules(): void**
```java
ruleEngine.clearRules();  // Remove all rules
```

#### Example
```java
RuleEngine engine = new RuleEngine();

// Add rules
Rule rule1 = new Rule("R001", "RoHS", "RoHS", "-", "Yes");
Rule rule2 = new Rule("R002", "Material", "Copper", "-", "Copper");
engine.addRule(rule1);
engine.addRule(rule2);

// Process text
ExtractionResult result = engine.processText(text, "doc.pdf");

// Get results
for (ExtractedField field : result.getFields()) {
    System.out.println(field.getFieldName() + ": " + field.getValue());
}
```

---

## UI

### OCRApplicationFrame
Main application window.

**Package:** `com.ocr.ui`

#### Constructor
```java
OCRApplicationFrame()  // Creates main window
```

Sets up:
- JFrame with title and size
- OCRApplicationPanel
- System look and feel

#### Methods
```java
public static void main(String[] args)  // Application entry point
```

#### Example
```java
OCRApplicationFrame frame = new OCRApplicationFrame();
frame.setVisible(true);
```

---

### OCRApplicationPanel
Main UI panel with all controls.

**Package:** `com.ocr.ui`

#### Constructor
```java
OCRApplicationPanel()  // Creates UI panel
```

Initializes:
- File picker
- Text display area
- Results table
- Rules table
- Control buttons
- Tesseract configuration

#### Key Components

**Upload Button**
```java
jButton(...) // Select PDF file
```

**Extract Button**
```java
extractButton // Run OCR and rule processing
```

**Export Buttons**
```java
exportCSVButton   // Export as CSV
exportJSONButton  // Export as JSON
```

**Configuration**
```java
tesseractPathField  // Tesseract installation path
configureTesseractButton  // Apply configuration
```

---

## Utilities

### ConfigManager
Application configuration management.

**Package:** `com.ocr.util`

#### Static Methods

**getProperty(String key): String**
```java
String path = ConfigManager.getProperty("tesseract.datapath");
```

**getProperty(String key, String defaultValue): String**
```java
String lang = ConfigManager.getProperty("tesseract.language", "eng");
```

**getTesseractDataPath(): String**
```java
String path = ConfigManager.getTesseractDataPath();
```

**getOCRLanguage(): String**
```java
String lang = ConfigManager.getOCRLanguage();
```

**getMaxPages(): int**
```java
int maxPages = ConfigManager.getMaxPages();  // Default: 10
```

**isCSVExportEnabled(): boolean**
```java
if (ConfigManager.isCSVExportEnabled()) {
    // CSV export available
}
```

**isJsonExportEnabled(): boolean**
```java
if (ConfigManager.isJsonExportEnabled()) {
    // JSON export available
}
```

#### Configuration File
Located at: `resources/config.properties`

```properties
tesseract.datapath=C:\\Program Files\\Tesseract-OCR\\tessdata
tesseract.language=eng
max.pages=10
output.format.csv=true
output.format.json=true
```

---

### RulesLoader
Load and save extraction rules.

**Package:** `com.ocr.util`

#### Static Methods

**loadRulesFromFile(String filePath): List<Rule>**
```java
List<Rule> rules = RulesLoader.loadRulesFromFile("rules.json");
```

Throws: `IOException` if file not found or invalid JSON

**saveRulesToFile(List<Rule> rules, String filePath): void**
```java
RulesLoader.saveRulesToFile(myRules, "output.json");
```

**getSampleRules(): List<Rule>**
```java
List<Rule> defaults = RulesLoader.getSampleRules();
```

Returns built-in sample rules:
- RoHS Compliant
- Material types
- Temperature specifications
- Certifications
- Packaging types

**createSampleRulesFile(): void**
```java
RulesLoader.createSampleRulesFile();  // Creates resources/sample_rules.json
```

#### Example
```java
// Load rules from file
List<Rule> rules = RulesLoader.loadRulesFromFile("my_rules.json");

// Add to engine
RuleEngine engine = new RuleEngine();
engine.addRules(rules);

// Modify and save
Rule newRule = new Rule("R100", "Custom", "keyword", "-", "value");
rules.add(newRule);
RulesLoader.saveRulesToFile(rules, "updated_rules.json");
```

---

### ExportUtil
Export extraction results.

**Package:** `com.ocr.util`

#### Static Methods

**exportToCSV(ExtractionResult result, String outputPath): void**
```java
ExportUtil.exportToCSV(result, "output.csv");
```

Creates CSV with columns:
- Document
- Field Name
- Value
- Confidence
- Rule ID

**exportToJSON(ExtractionResult result, String outputPath): void**
```java
ExportUtil.exportToJSON(result, "output.json");
```

Creates JSON with structure:
```json
{
  "document": "...",
  "extractionTime": "...",
  "fields": [...]
}
```

#### CSV Example Output
```
Document,Field Name,Value,Confidence,Rule ID
document.pdf,RoHS Compliant,Yes,1.00,R001
document.pdf,Material,Copper,1.00,R003
```

#### JSON Example Output
```json
{
  "document": "document.pdf",
  "extractionTime": "2024-04-01T10:30:45",
  "fields": [
    {
      "fieldName": "RoHS Compliant",
      "value": "Yes",
      "confidence": 1.00,
      "ruleId": "R001"
    }
  ]
}
```

---

## Complete Usage Example

```java
import com.ocr.models.*;
import com.ocr.services.*;
import com.ocr.util.*;

public class OCRExample {
    public static void main(String[] args) throws Exception {
        // 1. Initialize OCR Service
        OCRService ocr = new OCRService(
            "C:\\Program Files\\Tesseract-OCR\\tessdata"
        );
        
        // 2. Extract text from PDF
        String text = ocr.extractTextFromPDF("invoice.pdf");
        System.out.println("Extracted " + text.length() + " characters");
        
        // 3. Initialize Rule Engine
        RuleEngine engine = new RuleEngine();
        
        // 4. Load rules
        List<Rule> rules = RulesLoader.getSampleRules();
        engine.addRules(rules);
        
        // 5. Process text
        ExtractionResult result = engine.processText(text, "invoice.pdf");
        
        // 6. Display results
        System.out.println("Results for: " + result.getDocumentName());
        for (ExtractedField field : result.getFields()) {
            System.out.println(
                "  " + field.getFieldName() + 
                ": " + field.getValue() + 
                " (" + field.getConfidence() + ")"
            );
        }
        
        // 7. Export results
        ExportUtil.exportToCSV(result, "results.csv");
        ExportUtil.exportToJSON(result, "results.json");
        
        System.out.println("Processing complete!");
    }
}
```

---

**Version:** 1.0.0  
**Last Updated:** April 1, 2026
