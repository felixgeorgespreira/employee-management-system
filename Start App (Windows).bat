@echo off
REM Double-click to start the Employee Management System on Windows.
REM Needs Java 17 or newer (https://adoptium.net).
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Install JDK 21 from https://adoptium.net
    echo During install, turn on "Add to PATH", then double-click this file again.
    pause
    exit /b 1
)
start "" javaw -jar "%~dp0EmployeeManagementSystem.jar"
