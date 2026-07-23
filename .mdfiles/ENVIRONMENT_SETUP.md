# Java OCR Application - Environment Setup Guide

## Overview
This Java desktop application provides OCR (Optical Character Recognition) functionality with PDF text extraction, rule-based field processing, and UCAM database integration.

## Prerequisites
- **Java 17 or higher** - Required for compilation and runtime
- **Internet connection** - For downloading Maven dependencies

## Environment Setup

### 1. Project Structure
```
ocr-project/
├── .mvn/wrapper/          # Maven wrapper (local Maven installation)
├── src/main/java/         # Source code
├── src/main/resources/    # Configuration files
├── target/                # Build output (created after build)
├── config.properties      # Database and app configuration
├── sample_rules.json      # Rule definitions
├── pom.xml               # Maven project configuration
├── mvnw.cmd              # Maven wrapper script (Windows)
└── compile_and_run.bat   # Build and run script
```

### 2. Local Environment Setup

#### Option A: Using Maven Wrapper (Recommended)
The project includes a Maven wrapper that downloads and uses Maven locally.

```batch
# Navigate to project directory
cd C:\Users\harsh\Desktop\office\UCAM\OCR

# First run will download Maven automatically
./mvnw.cmd --version
```

#### Option B: Manual Maven Installation
If you prefer global Maven:
```batch
# Install Maven globally (optional)
choco install maven

# Then use regular mvn commands
mvn --version
```

### 3. Configuration

#### Database Configuration
Edit `config.properties`:
```properties
# Database settings
db.url=jdbc:mysql://localhost:3306/ucam
db.user=root
db.password=your_password

# OCR Settings
tessdata.path=C:/path/to/tessdata
```

#### Rules Configuration
Edit `sample_rules.json` to define extraction rules:
```json
[
  {
    "fieldName": "invoice_number",
    "keywords": ["Invoice", "Number", "No"],
    "pattern": "INV-\\d+"
  }
]
```

## Running the Application

### Method 1: Automated Script (Recommended)
```batch
# Build and run in one command
./compile_and_run.bat
```

### Method 2: Manual Maven Commands
```batch
# Download dependencies and build
./mvnw.cmd clean package -DskipTests

# Run the application
java -jar target/ocr-app.jar
```

### Method 3: Development Mode
```batch
# Compile only
./mvnw.cmd compile

# Run directly from compiled classes
./mvnw.cmd exec:java -Dexec.mainClass="com.ocr.Main"
```

## Features

### Core Functionality
- **PDF Text Extraction**: Uses Apache PDFBox for native text, falls back to Tesseract OCR
- **Rule-Based Processing**: Configurable keyword matching for field extraction
- **Swing GUI**: User-friendly interface for file selection and result viewing
- **Export Options**: CSV and JSON export of extracted data

### Database Integration
- **UCAM Database**: Saves extraction results to `ucam_extraction_results` table
- **iQuote Trigger**: Marks records as ready for SAP integration
- **Auto Table Creation**: Creates required tables if they don't exist

### UI Components
- File selection dialog
- Text extraction display
- Progress indicators
- Export buttons
- Database save/trigger buttons

## Troubleshooting

### Common Issues

#### 1. Java Not Found
```
Error: JAVA_HOME not found
```
**Solution**: Install Java 17+ and ensure it's in PATH
```batch
java -version
```

#### 2. Maven Download Issues
```
Could not transfer artifact
```
**Solution**: Check internet connection and proxy settings

#### 3. Database Connection Failed
```
SQLException: Access denied
```
**Solution**: Update `config.properties` with correct database credentials

#### 4. Tesseract Data Not Found
```
Tesseract data path not configured
```
**Solution**: Download Tesseract data files and update config
```batch
# Download from https://github.com/tesseract-ocr/tessdata
# Set path in config.properties
tessdata.path=C:/path/to/tessdata
```

### Build Issues
If build fails:
```batch
# Clean and rebuild
./mvnw.cmd clean
./mvnw.cmd package -DskipTests

# Check for errors
./mvnw.cmd compile
```

## Development

### Adding Dependencies
Edit `pom.xml` to add new dependencies:
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>new-library</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Code Structure
- `com.ocr.Main` - Application entry point
- `com.ocr.services.*` - Core business logic
- `com.ocr.ui.*` - Swing UI components
- `com.ocr.util.*` - Utilities and configuration
- `com.ocr.models.*` - Data models

## Environment Cleanup

### Remove Local Maven
```batch
# Delete .mvn directory and mvnw scripts
rmdir /s /q .mvn
del mvnw.cmd
del mvnw
```

### Remove Build Artifacts
```batch
# Clean Maven build
./mvnw.cmd clean

# Or manual cleanup
rmdir /s /q target
```

## Support
- Check `QUICKSTART.md` for detailed usage instructions
- Review `ARCHITECTURE.md` for system design
- See `DEPENDENCIES.md` for library information