# Quick Start Guide - Java OCR Application

Get the OCR application running in 5 minutes!

## Prerequisites

- **Java 17+** installed ( https://www.oracle.com/java/technologies/downloads/ )
- **Tesseract OCR** installed ( https://github.com/UB-Mannheim/tesseract/wiki )
- **~500MB free disk space**

## Step 1: Download Required Libraries (Automated)

### Option A: Automatic Download Script (Recommended)

A setup script will download all dependencies automatically:

```bash
# Windows
setup_dependencies.bat

# Linux/macOS
./setup_dependencies.sh
```

### Option B: Manual Download

If automatic script doesn't work, download these JAR files manually and place in `lib/` folder:

1. **Apache PDFBox** - Download from https://pdfbox.apache.org/download.cgi
   - pdfbox-3.0.0.jar
   - fontbox-3.0.0.jar
   - commons-io-2.11.0.jar
   - commons-logging-1.2.jar

2. **Tess4J** - Download from https://github.com/nguyenq/tess4j/releases
   - tess4j-5.x.x.jar

3. **JSON** - Download from https://mvnrepository.com/artifact/org.json/json
   - json-20230227.jar

Then create `lib/` folder:
```bash
mkdir lib
# Copy all downloaded JAR files to lib/
```

## Step 2: Compile and Run

### Windows:
```bash
# Option 1: Compile + Run (All in one)
compile_and_run.bat

# Option 2: Just run (if already compiled)
run.bat
```

### Linux/macOS:
```bash
# Option 1: Compile + Run (All in one)
chmod +x compile_and_run.sh
./compile_and_run.sh

# Option 2: Just run (if already compiled)
java -cp "bin:lib/*" com.ocr.Main
```

## Step 3: Configure Tesseract (First Time)

When application starts:

1. Click **"⚙️ Set Tesseract Path"**
2. Enter path: `C:\Program Files\Tesseract-OCR\tessdata` (Windows)
   - Or wherever you installed Tesseract
3. Click **"⚙️ Set Tesseract Path"** button
4. Success message should appear

## Step 4: Try It Out!

1. **Select a PDF**
   - Click **📁 Select PDF File**
   - Choose any PDF document

2. **Extract & Analyze**
   - Click **🔍 Extract & Analyze**
   - Wait for processing (30-60 seconds for OCR)
   - Results appear in table below

3. **Highlight Keywords**
   - Click **⭐ Highlight Keywords**
   - Extracted terms show in yellow

4. **Export Results**
   - Click **💾 Export CSV** for spreadsheet format
   - Click **💾 Export JSON** for structured format
   - Choose save location

Done! ✓

## Troubleshooting

### "Java command not found"
```bash
# Install Java 17 or higher
# https://www.oracle.com/java/technologies/downloads/
# Then verify:
java -version
```

### "Tesseract not found"
```bash
# Install Tesseract OCR
# Windows: https://github.com/UB-Mannheim/tesseract/wiki
# Linux: sudo apt-get install tesseract-ocr
# macOS: brew install tesseract

# Update path in app when it starts
```

### "ClassNotFoundException"
- Missing JAR files in `lib/` folder
- Run `setup_dependencies.bat` or download manually (see Step 1)
- Rebuild: Delete `bin/` folder and run compile_and_run.bat

### "Error extracting PDF"
- PDF may be corrupted or encrypted
- Try converting PDF to different format
- Check if Tesseract path is correct

### "Application crashes on startup"
- Check Java version: `java -version` (must be 17+)
- Check if lib folder exists with JARs
- Delete `bin/` folder and rebuild

## Next Steps

- **Customize Rules:** Edit `resources/sample_rules.json`
- **Configure App:** Edit `resources/config.properties`
- **Load Custom Rules:** Click "📋 Load Rules from File" in app
- **Process Batch:** Modify code to loop through multiple PDFs

## File Structure

```
OCR/
├── compile_and_run.bat       ← Run this to start!
├── lib/                       ← Put downloaded JARs here
├── bin/                       ← Auto-created after compile
├── src/                       ← Source code
├── resources/                 ← Config and sample rules
├── README.md                  ← Full documentation
└── QUICKSTART.md             ← This file
```

## Key Commands

```bash
# Compile only (no run)
javac -encoding UTF-8 --release 17 -d bin -cp "lib/*" src/main/java/com/ocr/**/*.java

# Run only (requires compilation first)
java -cp "bin;lib/*" com.ocr.Main

# Run with more memory (for large PDFs)
java -Xmx2g -cp "bin;lib/*" com.ocr.Main

# Check if Java is installed
java -version

# Check if Tesseract is installed
tesseract -v
```

## Tips

1. **Small PDFs:** Use for testing (faster processing)
2. **Scanned PDFs:** Tesseract will be used (slower but handles images)
3. **Multiple Rules:** Edit JSON file to add more extraction rules
4. **Batch Processing:** Modify Main.java to process folders
5. **Export Results:** Use CSV for Excel, JSON for databases

## Sample Rules

Pre-loaded sample rules detect:
- RoHS Compliant (keywords: "RoHS", "Lead Free")
- Material (Copper, Aluminum, Steel)
- Temperature specifications
- Certifications (ISO, CE)
- Packaging (Tube, Tray)

Customize in `resources/sample_rules.json`

## Performance

| Task | Time |
|------|------|
| Compile (first time) | 5-10 seconds |
| Text extraction (PDFBox) | 1-5 seconds |
| OCR extraction (Tesseract) | 30-120 seconds |
| Rule processing | 1-2 seconds |
| CSV/JSON export | < 1 second |

**Total time:** 30-130 seconds depending on PDF size and content

---

**Ready to extract?** Run: `compile_and_run.bat` (Windows) or `./compile_and_run.sh` (Linux/macOS)

For full documentation, see **README.md**
