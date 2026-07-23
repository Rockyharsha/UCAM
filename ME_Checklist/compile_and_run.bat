@echo off
REM ME Checklist – Maven Build and Run Script
REM Run this FIRST TIME (or after code changes) to compile and launch

setlocal enabledelayedexpansion

echo.
echo ====================================
echo   ME Checklist Build System
echo ====================================
echo.

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 8 or higher
    pause
    exit /b 1
)

REM Check Maven wrapper
if not exist "mvnw.cmd" (
    echo ERROR: mvnw.cmd not found.
    echo Make sure you are running this from the ME_Checklist folder.
    pause
    exit /b 1
)

echo [1/2] Building fat JAR with Maven...
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    echo.
    echo ERROR: Build failed! Check the output above.
    pause
    exit /b 1
)

echo.
echo [2/2] Launching ME Checklist...
echo ====================================
echo.

java -jar target\me-checklist.jar

pause
