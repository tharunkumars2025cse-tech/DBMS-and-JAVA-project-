@echo off
title Hostel Complaint Management System
echo ======================================================================
echo    HOSTEL COMPLAINT MANAGEMENT SYSTEM - LAUNCHER
echo ======================================================================
echo Starting application...

set "JAVA_EXE=%~dp0..\.dev_tools\jdk-17.0.21.1+2\bin\java.exe"
set "JAR_PATH=%~dp0target\HostelComplaintManagementSystem-1.0.0-jar-with-dependencies.jar"

if exist "%JAVA_EXE%" (
    if exist "%JAR_PATH%" (
        start "" "%JAVA_EXE%" -jar "%JAR_PATH%"
        exit /b 0
    )
)

java -jar "%JAR_PATH%"
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Could not start application.
    pause
)
