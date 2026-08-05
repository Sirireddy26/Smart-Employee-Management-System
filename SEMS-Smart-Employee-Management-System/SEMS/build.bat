@echo off
REM Compiles the Smart Employee Management System.
REM Requires a JDK (17 or newer) on your PATH -- run "java -version" and "javac -version" to check.

cd /d "%~dp0"

echo Compiling SEMS...
if exist bin rmdir /s /q bin
mkdir bin

dir /s /b src\main\java\*.java > sources.txt
javac --release 17 -cp "lib\sqlite-jdbc-3.42.0.0.jar" -d bin @sources.txt
if errorlevel 1 (
    echo Build failed.
    del sources.txt
    exit /b 1
)
del sources.txt

copy src\main\resources\schema.sql bin\schema.sql >nul

echo Build successful. Run run.bat to start the application.
