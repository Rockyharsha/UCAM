@echo off
REM Java OCR Application - Maven Build and Run Script
REM This script uses Maven wrapper to build and run the application

setlocal enabledelayedexpansion

echo.
echo ====================================
echo Java OCR Application Build System
echo ====================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    exit /b 1
)

echo [1/4] Checking Tesseract custom dictionary...
if exist "C:\Program Files\Tesseract-OCR\tessdata" (
    echo Deploying custom PCB dictionary to Tesseract...
    copy /y "resources\pcb_words.txt" "C:\Program Files\Tesseract-OCR\tessdata\eng.pcb_words" >nul 2>&1
) else (
    echo WARNING: Tesseract-OCR tessdata folder not found at standard location.
    echo          Custom dictionary will not be loaded.
)

echo.
echo [2/4] Downloading dependencies and building...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo.
    echo ERROR: Build failed!
    pause
    exit /b 1
)

echo [2/3] Build complete!

echo [3/3] Starting Application...
echo ====================================
echo.

REM Run the application
java -jar target/ocr-app.jar

pause
