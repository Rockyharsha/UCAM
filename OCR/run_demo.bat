@echo off
REM Java OCR Application - Demo Mode Launcher
REM Runs DemoFrame (no DB required) using the already-built jar.
REM Run compile_and_run.bat at least once first to build the jar.

echo.
echo ====================================
echo  OCR Demo Mode  (No DB required)
echo ====================================
echo.

if not exist "target\ocr-app.jar" (
    echo ERROR: target\ocr-app.jar not found.
    echo Please run compile_and_run.bat first to build the project.
    pause
    exit /b 1
)

echo Starting Demo Frame...
java -cp "target\ocr-app.jar" com.ocr.ui.DemoFrame

pause
