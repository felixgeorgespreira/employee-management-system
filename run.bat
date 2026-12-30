@echo off
REM Compile and run the Employee Management System (Windows).
REM Double-click this file, or run it from Command Prompt / PowerShell.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK not found. Install JDK 17 or newer from https://adoptium.net
    echo During install, turn on "Add to PATH" and "Set JAVA_HOME", then try again.
    pause
    exit /b 1
)
if not exist db.properties (
    echo db.properties is missing. Copy db.properties.example to db.properties and configure your own database.
    pause
    exit /b 1
)

if exist out rmdir /s /q out
REM -sourcepath compiles Main and every class it uses (works even if the folder path has spaces)
javac -encoding UTF-8 -d out -sourcepath src src\com\companyz\ems\Main.java
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp "out;lib\mysql-connector-j-9.1.0.jar" com.companyz.ems.Main db.properties
if errorlevel 1 pause
