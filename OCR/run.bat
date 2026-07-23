@echo off
REM Java OCR Application - Run Script
REM Runs the packaged Maven application

if not exist "target\ocr-app.jar" (
    echo ERROR: target\ocr-app.jar not found!
    echo Please run compile_and_run.bat first
    pause
    exit /b 1
)

echo Starting Java OCR Application...
java -jar target\ocr-app.jar

pause
