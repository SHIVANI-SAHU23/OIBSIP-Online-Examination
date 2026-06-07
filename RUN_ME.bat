@echo off
title Online Examination System — SHIVANI-SAHU23
color 0A

echo =====================================================
echo    ONLINE EXAMINATION SYSTEM
echo    OIBSIP Internship - Shivani Sahu (SHIVANI-SAHU23)
echo =====================================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java not found!
    echo Please install Java JRE 8 or above from:
    echo https://www.java.com/download/
    pause
    exit
)

echo Starting Online Examination System...
echo.

java -jar OnlineExamination.jar

pause
