@echo off
REM ME Checklist – Quick Run Script
REM Runs the already-built JAR (run compile_and_run.bat first if jar doesn't exist)

if not exist "target\me-checklist.jar" (
    echo ERROR: target\me-checklist.jar not found!
    echo Please run compile_and_run.bat first to build the project.
    pause
    exit /b 1
)

echo Starting ME Checklist...
java -jar target\me-checklist.jar

pause
