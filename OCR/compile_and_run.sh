#!/bin/bash
# Java OCR Application - Compile and Run Script for Linux/macOS

echo "===================================="
echo "Java OCR Application Build System"
echo "===================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Create bin directory
echo "[1/4] Cleaning old build files..."
rm -rf bin
mkdir -p bin

echo "[2/4] Compiling Java files..."

# Compile all Java files
javac -encoding UTF-8 --release 17 -d bin -cp "lib/*" \
  src/main/java/com/ocr/Main.java \
  src/main/java/com/ocr/models/Rule.java \
  src/main/java/com/ocr/models/ExtractedField.java \
  src/main/java/com/ocr/models/ExtractionResult.java \
  src/main/java/com/ocr/services/OCRService.java \
  src/main/java/com/ocr/services/RuleEngine.java \
  src/main/java/com/ocr/ui/OCRApplicationFrame.java \
  src/main/java/com/ocr/ui/OCRApplicationPanel.java \
  src/main/java/com/ocr/util/ConfigManager.java \
  src/main/java/com/ocr/util/ExportUtil.java \
  src/main/java/com/ocr/util/RulesLoader.java

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    exit 1
fi

echo "[3/4] Build complete!"

echo "[4/4] Copying resources..."
cp -r resources bin/resources 2>/dev/null || mkdir -p bin/resources

echo ""
echo "===================================="
echo "Starting Application..."
echo "===================================="
echo ""

# Run the application
java -cp "bin:lib/*" com.ocr.Main
