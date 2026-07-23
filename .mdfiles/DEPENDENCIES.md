# Java OCR Application - Dependencies

This file lists all required Java libraries and how to obtain them.

## Required Libraries

### 1. Apache PDFBox
**Purpose:** PDF text extraction and manipulation  
**Version:** 3.0.0+  
**Download:** https://pdfbox.apache.org/download.cgi

```
Files to add to lib/:
- pdfbox-3.0.0.jar
- fontbox-3.0.0.jar
- commons-io-2.11.0.jar
- commons-logging-1.2.jar
```

### 2. Tess4J (Tesseract Wrapper)
**Purpose:** Java wrapper for Tesseract OCR engine  
**Version:** 5.0.0+  
**Download:** https://github.com/nguyenq/tess4j/releases

```
Files to add to lib/:
- tess4j-5.x.x.jar
```

### 3. org.json
**Purpose:** JSON parsing and generation  
**Version:** 20230227+  
**Download:** https://mvnrepository.com/artifact/org.json/json

```
Files to add to lib/:
- json-20230227.jar
```

## Setup Instructions

### Option 1: Manual Download (Simple)

1. **Create lib folder** (if doesn't exist):
   ```bash
   mkdir lib
   ```

2. **Download and add each JAR file** to the `lib/` directory:
   - Apache PDFBox (3 files + 2 dependencies)
   - Tess4J (1 file)
   - org.json (1 file)

3. **Verify** all JARs are in `lib/`:
   ```bash
   ls -la lib/
   ```

4. **Run compile script**:
   ```bash
   ./compile_and_run.bat    # Windows
   ./compile_and_run.sh     # Linux/macOS
   ```

### Option 2: Using Maven (Recommended for Maven projects)

Create a `pom.xml` (see `pom.xml` file in project root):

```bash
mvn clean compile
mvn package
java -cp target/ocr-app-1.0.0-jar-with-dependencies.jar com.ocr.Main
```

### Option 3: Using Gradle

Create a `build.gradle`:

```gradle
dependencies {
    implementation 'org.apache.pdfbox:pdfbox:3.0.0'
    implementation 'net.sourceforge.tess4j:tess4j:5.6.0'
    implementation 'org.json:json:20230227'
}
```

## Download Links

### Apache PDFBox
- pdfbox: https://archive.apache.org/dist/pdfbox/
- fontbox: https://archive.apache.org/dist/pdfbox/
- commons: https://commons.apache.org/

### Tess4J
- GitHub: https://github.com/nguyenq/tess4j
- Releases: https://github.com/nguyenq/tess4j/releases
- Maven: https://mvnrepository.com/artifact/net.sourceforge.tess4j/tess4j

### org.json
- Maven Central: https://mvnrepository.com/artifact/org.json/json
- Direct: https://github.com/stleary/JSON-java

## Detailed Library Breakdown

```
lib/
├── Apache PDFBox (core library + dependencies)
│   ├── pdfbox-3.0.0.jar                 (Core PDF handling)
│   ├── fontbox-3.0.0.jar                (Font support)
│   ├── commons-io-2.11.0.jar            (IO utilities)
│   ├── commons-logging-1.2.jar          (Logging bridge)
│   └── [other PDFBox dependencies]
│
├── Tess4J (Tesseract wrapper)
│   ├── tess4j-5.x.x.jar                 (Main library)
│   └── [included native libraries]
│
└── JSON Processing
    └── json-20230227.jar                (JSON library)
```

## Native Libraries (Tesseract)

**Important:** Tess4J requires **Tesseract OCR engine** installed on system:

### Windows Installation
1. Download: https://github.com/UB-Mannheim/tesseract/wiki
2. Run installer (default: `C:\Program Files\Tesseract-OCR`)
3. Configure in app: Settings → Tesseract Data Path

### Linux Installation
```bash
# Ubuntu/Debian
sudo apt-get install tesseract-ocr

# CentOS/RHEL
sudo yum install tesseract
```

### macOS Installation
```bash
# Using Homebrew
brew install tesseract
```

## Version Compatibility

| Component | Minimum Version | Tested Version |
|-----------|-----------------|-----------------|
| Java | 17 | 17, 18, 19, 20, 21 |
| PDFBox | 3.0.0 | 3.0.0+ |
| Tess4J | 5.0.0 | 5.6.0+ |
| org.json | 20220924 | 20230227 |

## Classpath Configuration

### On Windows:
```bash
javac -cp "lib\*" ...
java -cp "bin;lib\*" com.ocr.Main
```

### On Linux/macOS:
```bash
javac -cp "lib/*" ...
java -cp "bin:lib/*" com.ocr.Main
```

## Checking Dependencies

Verify all JARs are working:

```java
// Test individual dependencies
java -cp "lib/*" org.apache.pdfbox.pdfparser.PDFParser
java -cp "lib/*" net.sourceforge.tess4j.Tesseract
java -cp "lib/*" org.json.JSONObject
```

## Troubleshooting

### ClassNotFoundException
- **Cause:** JAR file not in classpath or lib directory
- **Fix:** Add missing JAR to `lib/` folder and rebuild

### NoClassDefFoundError
- **Cause:** JAR dependencies not included
- **Fix:** Ensure transitive dependencies are in lib/ folder

### UnsatisfiedLinkError (Tess4J)
- **Cause:** Tesseract not installed on system
- **Fix:** Install Tesseract OCR engine (see above)

### OutOfMemoryError
- **Cause:** JVM heap too small for large PDFs
- **Fix:** Increase heap: `java -Xmx2g -cp ...`

## Clean Rebuild

If experiencing issues, clean rebuild:

```bash
# Remove compiled and build artifacts
rm -rf bin/

# Run compile script
./compile_and_run.bat    # Windows
./compile_and_run.sh     # Linux/macOS
```

---

**Last Updated:** April 1, 2026
