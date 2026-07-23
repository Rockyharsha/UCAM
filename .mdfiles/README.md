# Java OCR Application

A desktop OCR application built with Java, Swing, and Tesseract OCR engine for intelligent document text extraction with rule-based field mapping.

## Features

- **PDF Text Extraction**
  - Automatic detection of selectable text using Apache PDFBox
  - Fallback to Tesseract OCR for scanned/image-based PDFs
  - Multi-page support (processes up to 10 pages)

- **Rule-Based Field Extraction**
  - Define custom rules with keywords
  - Single keyword rules: "IF keyword found → assign value"
  - Dual keyword rules: "IF keyword1 AND keyword2 found → assign value"
  - Import/export rules as JSON

- **User Interface**
  - Modern Swing-based GUI
  - Real-time text display
  - Interactive results table
  - Keyword highlighting in extracted text

- **Data Export**
  - Export results to CSV format
  - Export results to JSON format
  - Maintains confidence scores and rule IDs

- **Configuration**
  - Configurable Tesseract path and language
  - Settings file for application defaults
  - Sample rules included

## Requirements

### Software Dependencies

1. **Java 17 or Higher**
   - Download: https://www.oracle.com/java/technologies/downloads/

2. **Tesseract OCR Engine**
   - Download: https://github.com/UB-Mannheim/tesseract/wiki
   - Standard installation path: `C:\Program Files\Tesseract-OCR`

3. **Required Java Libraries** (included in setup)
   - Apache PDFBox (PDF text extraction)
   - Tess4J (Tesseract Java wrapper)
   - org.json (JSON processing)

### System Requirements

- Windows 10/11 (or Linux/macOS with Java)
- 2GB RAM minimum
- 500MB disk space

## Installation

### Step 1: Set Up Java

1. Install Java 17 or higher
2. Verify installation:
   ```bash
   java -version
   ```

### Step 2: Install Tesseract OCR

1. Download installer from: https://github.com/UB-Mannheim/tesseract/wiki
2. Run installer (default path: `C:\Program Files\Tesseract-OCR`)
3. Note the installation path (you'll need it in the app)

### Step 3: Compile the Application

#### On Windows (PowerShell or CMD):

```batch
# Navigate to project directory
cd "C:\Users\harsh\Desktop\office\UCAM\OCR"

# Compile all Java files
javac -encoding UTF-8 -cp "lib\*" -d bin src\main\java\com\ocr\*.java src\main\java\com\ocr\models\*.java src\main\java\com\ocr\services\*.java src\main\java\com\ocr\ui\*.java src\main\java\com\ocr\util\*.java
```

#### On Linux/macOS:

```bash
cd ~/ocr-app
javac -encoding UTF-8 -cp "lib/*" -d bin src/main/java/com/ocr/*.java src/main/java/com/ocr/models/*.java src/main/java/com/ocr/services/*.java src/main/java/com/ocr/ui/*.java src/main/java/com/ocr/util/*.java
```

### Step 4: Run the Application

#### Quick Start (Windows):
```batch
run.bat
```

#### Manual Run:
```bash
java -cp "bin;lib\*" com.ocr.Main
```

## Usage Guide

### 1. **Select PDF File**
   - Click "📁 Select PDF File" button
   - Choose a PDF document to analyze

### 2. **Configure Tesseract (First Time Only)**
   - Enter Tesseract installation path (default: `C:\Program Files\Tesseract-OCR\tessdata`)
   - Click "⚙️ Set Tesseract Path"

### 3. **Load Rules (Optional)**
   - Click "📋 Load Rules from File" to load custom rules
   - Or use pre-loaded sample rules
   - Edit `resources/sample_rules.json` to customize rules

### 4. **Extract & Analyze**
   - Click "🔍 Extract & Analyze" button
   - Results appear in the "Results" tab
   - Raw OCR text displays in the text area

### 5. **Highlight Results**
   - Click "⭐ Highlight Keywords" to highlight extracted terms
   - Yellow highlighting shows detected keywords

### 6. **Export Results**
   - Click "💾 Export CSV" for tabular format
   - Click "💾 Export JSON" for structured format
   - Choose save location and filename

## Configuration

### config.properties

Located at: `resources/config.properties`

```properties
# Tesseract OCR Configuration
tesseract.datapath=C:\\Program Files\\Tesseract-OCR\\tessdata
tesseract.language=eng
max.pages=10

# Export Options
output.format.csv=true
output.format.json=true
```

### Custom Rules (sample_rules.json)

Located at: `resources/sample_rules.json`

Example rule structure:

```json
{
  "id": "R001",
  "fieldName": "RoHS Compliant",
  "keyword1": "RoHS",
  "keyword2": "-",
  "mappedValue": "Yes",
  "description": "Matches RoHS compliance marking",
  "active": true
}
```

**Rule Fields:**
- `id`: Unique rule identifier
- `fieldName`: Output field name
- `keyword1`: Primary search term (required)
- `keyword2`: Secondary search term (use "-" for single keyword rules)
- `mappedValue`: Value assigned when rule matches
- `description`: Optional rule description
- `active`: Enable/disable rule

## Project Structure

```
OCR/
├── src/main/java/com/ocr/
│   ├── Main.java                          # Entry point
│   ├── models/
│   │   ├── Rule.java                      # Rule definition
│   │   ├── ExtractedField.java            # Extracted field model
│   │   └── ExtractionResult.java          # Complete result model
│   ├── services/
│   │   ├── OCRService.java                # PDF + Tesseract handling
│   │   └── RuleEngine.java                # Rule processing
│   ├── ui/
│   │   ├── OCRApplicationFrame.java       # Main window
│   │   └── OCRApplicationPanel.java       # UI components
│   └── util/
│       ├── ConfigManager.java             # Configuration loader
│       ├── ExportUtil.java                # Export to CSV/JSON
│       └── RulesLoader.java               # Rules JSON loader
├── resources/
│   ├── config.properties                  # Application config
│   └── sample_rules.json                  # Sample rules
├── README.md                              # This file
└── run.bat                                # Windows batch runner
```

## Key Classes

### OCRService
Handles PDF text extraction and OCR processing.
- Tries PDFBox first (for selectable text)
- Falls back to Tesseract OCR (for scanned PDFs)
- Configurable language support

### RuleEngine
Processes extracted text against defined rules.
- Single keyword matching
- Dual keyword matching (both keywords must be present)
- Field-based rule organization
- Result scoring with confidence

### ExtractionResult
Represents complete extraction with:
- Document metadata
- Extracted fields with confidence scores
- Raw text content
- Extraction method used

## Troubleshooting

### Tesseract Not Found
- Verify installation path: `C:\Program Files\Tesseract-OCR\tessdata` exists
- Update path in app: Settings → Configure Tesseract Path
- Ensure tessdata folder contains `.traineddata` files

### No Text Extracted from PDF
- Check if PDF is corrupted
- Try converting to different PDF format
- Verify Tesseract is working: `run.bat` should show no errors

### Out of Memory Error
- Increase heap size: `java -Xmx2g -cp "bin;lib\*" com.ocr.Main`
- Process smaller PDFs (less than 50 pages)
- Reduce DPI in OCRService (currently 300 DPI)

### Compilation Errors
- Ensure Java 17+ is installed: `java -version`
- Verify all library files are in `lib/` folder
- Check file encoding: UTF-8 required

## Adding Your Own Rules

1. **Edit sample_rules.json:**
   ```json
   {
     "id": "R100",
     "fieldName": "Your Field",
     "keyword1": "search term",
     "keyword2": "-",
     "mappedValue": "result value",
     "active": true
   }
   ```

2. **Reload in app:**
   - Click "📋 Load Rules from File"
   - Select your modified JSON file

## Export Formats

### CSV Output Example
```
Document,Field Name,Value,Confidence,Rule ID
document.pdf,RoHS Compliant,Yes,1.00,R001
document.pdf,Material,Copper,1.00,R003
```

### JSON Output Example
```json
{
  "document": "document.pdf",
  "extractionTime": "2024-04-01T10:30:45",
  "extractionMethod": "RuleEngine",
  "averageConfidence": 1.00,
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

## Performance Tips

1. **Limit PDF Pages:** Edit config.properties `max.pages=10`
2. **Use PDFBox-compatible PDFs:** Faster than OCR
3. **Optimize Rule Count:** Fewer rules = faster processing
4. **Lower OCR DPI:** Edit OCRService.java line ~130

## Logging

Logs are printed to console with timestamps. Adjust logging level in `Main.java`:

```java
Logger.getLogger("com.ocr").setLevel(Level.INFO);  // Change to WARNING, SEVERE, etc.
```

## Future Enhancements

- [ ] Multi-language support
- [ ] Regex pattern matching in rules
- [ ] Database storage for rules and results
- [ ] Batch processing multiple PDFs
- [ ] Advanced pattern recognition (ML-based)
- [ ] Template-based field mapping

## License

This project is provided as-is for educational and commercial use.

## Support / Issues

For issues or feature requests, update the `.rules` file or modify source code as needed.

---

**Version:** 1.0.0  
**Last Updated:** April 1, 2026  
**Java Version:** 17+
