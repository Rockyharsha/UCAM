# Java OCR Application - Architecture

Technical overview and design patterns used in the OCR application.

## Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│           User Interface (Swing)                    │
│  ┌──────────────────────────────────────────────┐  │
│  │ OCRApplicationFrame (Main Window)            │  │
│  │ └─ OCRApplicationPanel (UI Components)       │  │
│  │    ├─ File Selection                         │  │
│  │    ├─ Text Display Area                      │  │
│  │    ├─ Results Table                          │  │
│  │    ├─ Rules Table                            │  │
│  │    └─ Export Controls                        │  │
│  └──────────────────────────────────────────────┘  │
└────────────┬────────────────────────────────────────┘
             │
      ┌──────┴──────────────────────┐
      │                             │
      ▼                             ▼
┌──────────────────┐      ┌──────────────────┐
│   OCRService     │      │   RuleEngine     │
│  (extraction)    │      │  (processing)    │
│                  │      │                  │
│ • PDFBox →       │      │ • Keyword match  │
│   selectable     │      │ • Field extract  │
│   text           │      │ • Confidence     │
│ • Fallback →     │      │   scoring        │
│   Tesseract OCR  │      │ • Result build   │
└──────────────────┘      └──────────────────┘
      ▲                             ▲
      │                             │
      └──────────────┬──────────────┘
                     │
            ┌────────┴────────┐
            │                 │
            ▼                 ▼
      ┌──────────────┐  ┌───────────────┐
      │   Models     │  │  Utilities    │
      │              │  │               │
      │ • Rule       │  │ • ConfigMgr   │
      │ • ExtrField  │  │ • RulesLoader │
      │ • ExtrResult │  │ • ExportUtil  │
      └──────────────┘  └───────────────┘
            ▲                    ▲
            └────────┬───────────┘
                     │
            ┌────────▼────────┐
            │  Resources      │
            │  • config.prop  │
            │  • rules.json   │
            └─────────────────┘
```

## Component Breakdown

### 1. UI Layer (Swing)

**OCRApplicationFrame.java**
- Main JFrame window
- Hosts OCRApplicationPanel
- Configures look and feel
- Entry point for GUI

**OCRApplicationPanel.java**
- Main UI component panel
- Contains all controls and displays
- Manages user interactions
- Coordinates between services

Components:
- JFileChooser: PDF file selection
- JTextArea: Raw text display
- JTable: Results and rules display
- Buttons: Actions (extract, export, highlight)
- Fields: Configuration inputs

### 2. Service Layer

**OCRService.java** (Text Extraction)
```java
Strategy Pattern: Try → Fallback
1. PDFBox extraction (fast, for text PDFs)
   ↓ (if empty text)
2. Tesseract OCR (slower, for scanned PDFs)
```

Methods:
- `extractTextFromPDF()`: Main entry point
- `extractWithPDFBox()`: Uses Apache PDFBox
- `extractWithTesseract()`: Uses Tess4J wrapper

Features:
- Multi-page support (up to 10 pages)
- 300 DPI OCR rendering
- Language configurable
- Graceful fallback

**RuleEngine.java** (Field Extraction)
```java
Using pattern: Rule Matching Engine
1. Load rules from JSON/sample
2. For each rule, check if keywords match text
3. If match → extract field with mapped value
4. Return ExtractionResult with all fields
```

Methods:
- `processText()`: Main processing
- `addRule()`: Add extraction rules
- `addRules()`: Batch rule loading
- `getRulesByField()`: Lookup optimization

Features:
- Single keyword rules
- Dual keyword rules (both required)
- Field-based indexing (HashMap)
- Active/inactive rule support

### 3. Model Layer

**Rule.java**
- Represents extraction rule
- `keyword1`: Primary search term
- `keyword2`: Optional secondary term (use "-" for single keyword)
- `mappedValue`: Result value
- `matches()`: Check if rule applies to text

**ExtractedField.java**
- Individual extracted field
- `fieldName`: Name of field
- `value`: Extracted value
- `confidence`: 0.0 to 1.0 score
- `ruleId`: Which rule matched

**ExtractionResult.java**
- Complete extraction result
- `documentName`: Source PDF
- `rawText`: Full extracted text
- `fields`: List of ExtractedField
- `extractionMethod`: "PDFBox", "Tesseract", "RuleEngine"
- `extractionTime`: Timestamp

### 4. Utility Layer

**ConfigManager.java**
- Singleton pattern for configuration
- Loads from `config.properties`
- Provides getters for settings
- Defaults if file missing

**RulesLoader.java**
- Load rules from JSON file
- Save rules to JSON file
- Provide sample rules
- JSON serialization/deserialization

**ExportUtil.java**
- Export ExtractionResult to CSV
- Export ExtractionResult to JSON
- CSV escaping for special chars
- JSON escaping for special chars

## Data Flow

### Extraction Pipeline

```
User Action (Select PDF)
        ↓
[OCRService]
  ├─ PDFBox.getText()
  │  ├─ Success? → Return text
  │  └─ Empty? → Continue
  └─ Tesseract.doOCR()
     └─ Return text
        ↓
[RuleEngine]
  ├─ For each rule
  │  ├─ Check: rule.matches(text)
  │  ├─ If true: create ExtractedField
  │  └─ Add to result
  └─ Return ExtractionResult
     ↓
[UI Updates]
  ├─ Display raw text
  ├─ Show results table
  ├─ Enable export buttons
  └─ Display success message
```

### Export Pipeline

```
ExtractionResult
        ↓
[ExportUtil]
  ├─ CSV Export
  │  ├─ Escape special chars
  │  ├─ Format rows
  │  └─ Write file
  │
  └─ JSON Export
     ├─ Build JSON objects
     ├─ Escape strings
     └─ Write file
        ↓
Output file created
```

## Design Patterns Used

### 1. Strategy Pattern
- **Context:** OCRService
- **Strategies:** PDFBox extraction, Tesseract OCR
- **Decision:** Based on text availability

### 2. Rule Engine Pattern
- **Rules:** Condition → Action
- **Conditions:** Keyword matches
- **Actions:** Field extraction with value

### 3. Singleton Pattern
- **ConfigManager:** Single instance for app-wide config

### 4. Factory Pattern
- **ExtractionResult:** Created by RuleEngine
- **ExtractedField:** Created and populated

### 5. Model-View-Controller (MVC)
- **Model:** Rule, ExtractedField, ExtractionResult
- **View:** OCRApplicationPanel (Swing)
- **Controller:** Event handlers in panel

### 6. Service Locator
- **Services:** OCRService, RuleEngine
- **Access:** Through OCRApplicationPanel

## Class Dependencies

```
Main.java
  └─ OCRApplicationFrame
     └─ OCRApplicationPanel
        ├─ OCRService
        ├─ RuleEngine
        ├─ ConfigManager
        ├─ RulesLoader
        ├─ ExportUtil
        └─ Models (Rule, ExtractionResult, ExtractedField)
```

## Threading Model

- **Main Thread:** Swing UI event dispatch
- **Background Thread:** PDF extraction (to prevent UI freeze)
  ```java
  new Thread(() -> {
      String text = ocrService.extractTextFromPDF(path);
      SwingUtilities.invokeLater(() -> updateUI());
  }).start();
  ```

## Configuration Management

**Flow:**
```
config.properties
      ↓
ConfigManager (loads on startup)
      ↓
Static methods accessed throughout app
```

**Settings:**
- Tesseract path
- OCR language
- Max pages
- Export format flags

## Error Handling

**Levels:**
1. **User Level:** JOptionPane dialogs
2. **Service Level:** Try-catch with logging
3. **Framework Level:** Java exceptions

**Strategy:**
- Graceful degradation
- User-friendly messages
- Detailed logging
- Exception recovery where possible

## Performance Considerations

### Optimization Strategies

1. **Rule Indexing**
   ```java
   rulesByField: HashMap<String, List<Rule>>
   // O(1) lookup for field-specific rules
   ```

2. **Text Processing**
   - Cache lowercase text (single conversion)
   - Early exit on first keyword match

3. **PDF Processing**
   - Limit to 10 pages
   - 300 DPI for OCR (balanced quality/speed)

4. **Threading**
   - Background extraction (non-blocking UI)
   - Progress indication during processing

### Memory Management

- Document closed after extraction
- Renderer disposed after rendering
- Large arrays in memory briefly
- Recommend 2GB JVM heap for large batches

## Extensibility

### Adding New Features

**1. New Export Format:**
```java
// ExportUtil.java
public static void exportToXML(ExtractionResult result, String path) {
    // Implementation
}
```

**2. Advanced Rule Matching:**
```java
// Rule.java - Add regex support
public boolean matchesRegex(String text) {
    Pattern pattern = Pattern.compile(pattern);
    // Implementation
}
```

**3. Database Storage:**
```java
// New service: DatabaseService
public void saveResult(ExtractionResult result) {
    // Save to database
}
```

**4. Batch Processing:**
```java
// Main.java or new BatchProcessor
for (File pdf : pdfFolder.listFiles()) {
    processDocument(pdf);
}
```

## Dependencies

```
Java 17+
  ├─ Apache PDFBox 3.0.0+
  │  ├─ fontbox
  │  ├─ commons-io
  │  └─ commons-logging
  │
  ├─ Tess4J 5.0.0+
  │  └─ Tesseract OCR (native)
  │
  └─ org.json 20230227+
```

## Testing Considerations

### Unit Test Areas

1. **Rule.matches()**
   - Single keyword matching
   - Dual keyword matching
   - Null/empty inputs

2. **RuleEngine.processText()**
   - Single rule match
   - Multiple rules
   - No matches
   - Rule ordering

3. **ExportUtil**
   - CSV escaping
   - JSON escaping
   - File writing

### Integration Test Areas

1. **Full extraction pipeline**
2. **PDF with text vs OCR required**
3. **Export and re-import**
4. **Rule loading from file**

## Future Architecture Improvements

1. **Plugin system** for custom rules
2. **Database backend** for rule/result storage
3. **Async batch processing** with queue
4. **REST API** for headless usage
5. **Web UI** alternative to Swing
6. **Machine learning** for OCR improvement
7. **Template-based** field detection

---

**Version:** 1.0.0  
**Last Updated:** April 1, 2026
