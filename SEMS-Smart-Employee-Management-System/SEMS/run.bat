@echo off
REM Runs the Smart Employee Management System.
REM Builds automatically the first time if bin\ doesn't exist yet.

cd /d "%~dp0"

if not exist bin\com (
    echo No build found -- compiling first...
    call build.bat
)

java -cp "bin;lib\sqlite-jdbc-3.42.0.0.jar" com.sems.Main
